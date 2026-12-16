package id.ac.umko.jadwalolahraga;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.CopyrightOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Peta asli (OpenStreetMap lewat osmdroid) untuk menampilkan posisi pengguna dan rute GPS.
 * Tidak memerlukan API key. Membutuhkan koneksi internet untuk mengunduh tile peta.
 */
public class MapRouteView extends FrameLayout {

    /** MapView yang tetap bisa di-geser/zoom walau berada di dalam ScrollView. */
    private static class TouchSafeMapView extends MapView {
        TouchSafeMapView(Context c) { super(c); }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            ViewParent p = getParent();
            if (p != null) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                    case MotionEvent.ACTION_POINTER_DOWN:
                    case MotionEvent.ACTION_MOVE:
                        p.requestDisallowInterceptTouchEvent(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        p.requestDisallowInterceptTouchEvent(false);
                        break;
                    default:
                        break;
                }
            }
            return super.dispatchTouchEvent(ev);
        }
    }

    private final MapView map;
    private final Polyline line;
    private final Marker startMarker;
    private final Marker endMarker;
    private MyLocationNewOverlay myLoc;
    private boolean myLocOn = false;
    private boolean hasRoute = false;

    public MapRouteView(Context c) {
        super(c);

        // Konfigurasi osmdroid: cache di folder cache aplikasi (tanpa izin penyimpanan)
        IConfigurationProvider cfg = Configuration.getInstance();
        cfg.load(c, c.getSharedPreferences("osmdroid", Context.MODE_PRIVATE));
        cfg.setUserAgentValue(c.getPackageName());
        File base = new File(c.getCacheDir(), "osmdroid");
        cfg.setOsmdroidBasePath(base);
        cfg.setOsmdroidTileCache(new File(base, "tiles"));

        map = new TouchSafeMapView(c);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.setMinZoomLevel(3.0);
        map.setMaxZoomLevel(19.0);
        map.getController().setZoom(5.0);
        map.getController().setCenter(new GeoPoint(-2.5, 118.0)); // Indonesia, sebelum lokasi didapat
        addView(map, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        line = new Polyline(map);
        line.getOutlinePaint().setColor(Ui.PRIMARY);
        line.getOutlinePaint().setStrokeWidth(Ui.dp(c, 5));
        line.getOutlinePaint().setStrokeCap(Paint.Cap.ROUND);
        line.getOutlinePaint().setStrokeJoin(Paint.Join.ROUND);
        map.getOverlays().add(line);

        startMarker = dotMarker(c, Ui.SUCCESS);
        endMarker = dotMarker(c, Ui.DANGER);
        map.getOverlays().add(startMarker);
        map.getOverlays().add(endMarker);
        map.getOverlays().add(new CopyrightOverlay(c)); // atribusi © OpenStreetMap

        // Tombol "Lokasiku"
        TextView btn = new TextView(c);
        btn.setText("◎ Lokasiku");
        btn.setTextSize(13);
        btn.setTextColor(Ui.PRIMARY);
        btn.setPadding(Ui.dp(c, 12), Ui.dp(c, 8), Ui.dp(c, 12), Ui.dp(c, 8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Ui.CARD);
        bg.setCornerRadius(Ui.dp(c, 18));
        bg.setStroke(Ui.dp(c, 1), Ui.MAP_BTN_STROKE);
        btn.setBackground(bg);
        btn.setElevation(Ui.dp(c, 3));
        btn.setOnClickListener(v -> recenter());
        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.setMargins(0, Ui.dp(c, 10), Ui.dp(c, 10), 0);
        addView(btn, lp);
    }

    private Marker dotMarker(Context c, int color) {
        Marker m = new Marker(map);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        d.setStroke(Ui.dp(c, 2), Color.WHITE);
        d.setSize(Ui.dp(c, 16), Ui.dp(c, 16));
        m.setIcon((Drawable) d);
        m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        m.setOnMarkerClickListener((mk, mv) -> true); // tanpa info window
        m.setEnabled(false);
        return m;
    }

    /** Aktifkan titik biru posisi pengguna (butuh izin lokasi sudah diberikan). */
    public void enableMyLocation() {
        if (myLocOn) return;
        if (myLoc == null) {
            myLoc = new MyLocationNewOverlay(new GpsMyLocationProvider(getContext()), map);
            map.getOverlays().add(myLoc);
        }
        try {
            myLoc.enableMyLocation();
            myLocOn = true;
            myLoc.runOnFirstFix(() -> map.post(() -> {
                if (!hasRoute && myLoc.getMyLocation() != null) {
                    map.getController().setZoom(17.0);
                    map.getController().animateTo(myLoc.getMyLocation());
                }
            }));
        } catch (SecurityException ignored) {
            // izin belum diberikan
        }
    }

    public void disableMyLocation() {
        if (myLoc != null && myLocOn) myLoc.disableMyLocation();
        myLocOn = false;
    }

    /** Pindahkan kamera ke posisi pengguna saat ini. */
    public void recenter() {
        if (myLoc != null && myLoc.getMyLocation() != null) {
            if (map.getZoomLevelDouble() < 16) map.getController().setZoom(17.0);
            map.getController().animateTo(myLoc.getMyLocation());
        } else {
            Ui.toast(getContext(), "Menunggu sinyal GPS…");
        }
    }

    /** Tampilkan rute lalu zoom agar seluruh rute terlihat. */
    public void setPoints(List<double[]> p) { setPoints(p, false); }

    /**
     * @param live true saat pelacakan berjalan: kamera mengikuti titik terakhir (zoom tidak diubah);
     *             false untuk melihat rute riwayat: zoom menyesuaikan seluruh rute.
     */
    public void setPoints(List<double[]> p, boolean live) {
        final List<GeoPoint> g = new ArrayList<>();
        for (double[] d : p) g.add(new GeoPoint(d[0], d[1]));
        line.setPoints(g);
        hasRoute = !g.isEmpty();

        startMarker.setEnabled(!g.isEmpty());
        endMarker.setEnabled(g.size() >= 2);
        if (!g.isEmpty()) startMarker.setPosition(g.get(0));
        if (g.size() >= 2) endMarker.setPosition(g.get(g.size() - 1));

        if (!g.isEmpty()) {
            GeoPoint last = g.get(g.size() - 1);
            if (live) {
                if (g.size() == 1) map.getController().setZoom(18.0);
                map.getController().animateTo(last);
            } else if (g.size() == 1) {
                map.getController().setZoom(18.0);
                map.getController().setCenter(last);
            } else {
                final BoundingBox bb = BoundingBox.fromGeoPoints(g);
                if (map.getWidth() > 0) {
                    map.zoomToBoundingBox(bb, true, Ui.dp(getContext(), 40));
                } else {
                    map.addOnFirstLayoutListener((v, l, t, r, b) ->
                            map.zoomToBoundingBox(bb, true, Ui.dp(getContext(), 40)));
                }
            }
        }
        map.invalidate();
    }

    public void onResume() { map.onResume(); }

    public void onPause() {
        disableMyLocation();
        map.onPause();
    }

    public void onDetach() { map.onDetach(); }
}