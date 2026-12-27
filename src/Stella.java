package cn.huangzhenyang.stella;

import static java.lang.Math.*;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.RemoteViews;

public class Stella extends AppWidgetProvider {
  public static class Moon extends Stella {}

  public static class Chart extends Stella {}

  public static class Atlas extends Stella {}

  static final String NEXT = "cn.huangzhenyang.stella.NEXT";

  public void onReceive(Context c, Intent i) {
    if (!NEXT.equals(i.getAction())) {
      super.onReceive(c, i);
      return;
    }
    int id = i.getIntExtra("widget", -1);
    if (id >= 0) draw(c, AppWidgetManager.getInstance(c), id, true);
  }

  public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    for (int id : ids) draw(c, m, id, false);
  }

  public void onDeleted(Context c, int[] ids) {
    for (int id : ids) c.getSharedPreferences("views", 0).edit().remove("" + id).apply();
  }

  void draw(Context c, AppWidgetManager m, int id, boolean next) {
    SharedPreferences prefs = c.getSharedPreferences("views", 0);
    boolean moon = this instanceof Moon, atlas = this instanceof Atlas;
    int n = (prefs.getInt("" + id, 0) + (next ? 1 : 0)) % (moon ? 2 : 3);
    if (next) prefs.edit().putInt("" + id, n).apply();
    RemoteViews v =
        new RemoteViews(
            c.getPackageName(), moon ? R.layout.moon : atlas ? R.layout.atlas : R.layout.chart);
    if (moon) v.setImageViewBitmap(R.id.art, phase(c, n));
    else
      v.setImageViewResource(
          R.id.art,
          (atlas
                  ? new int[] {R.drawable.milky, R.drawable.solar, R.drawable.m31}
                  : new int[] {R.drawable.dipper, R.drawable.orion, R.drawable.queen})
              [n]);
    Intent i = new Intent(c, getClass()).setAction(NEXT).putExtra("widget", id);
    v.setOnClickPendingIntent(
        R.id.art,
        PendingIntent.getBroadcast(
            c, id, i, 0x04000000 /* FLAG_IMMUTABLE */ | PendingIntent.FLAG_UPDATE_CURRENT));
    m.updateAppWidget(id, v);
  }

  static double sn(double a) {
    return sin(toRadians(a));
  }

  static Bitmap phase(Context c, int mode) {
    double d = System.currentTimeMillis() / 86400000.0 - 10957.5;
    double D = 297.85019 + 12.19074912 * d,
        M = 357.5291 + .98560028 * d,
        L = 134.9634 + 13.06499295 * d;
    double a =
        toRadians(
            (D
                    + 6.289 * sn(L)
                    - 2.014 * sn(M)
                    + 1.274 * sn(2 * D - L)
                    + .658 * sn(2 * D)
                    + .214 * sn(2 * L)
                    + 360)
                % 360);
    int k = (int) round(a * 4 / PI) % 8;
    String name =
        new String[] {"新 月", "蛾 眉 月", "上 弦 月", "盈 凸 月", "满 月", "亏 凸 月", "下 弦 月", "残 月"}[k];
    Bitmap out = Bitmap.createBitmap(700, 555, Bitmap.Config.ARGB_8888);
    Canvas canvas = new Canvas(out);
    Paint p = new Paint(7);
    p.setShader(new RadialGradient(350, 202, 198, 0x88bbdfff, 0x00193165, Shader.TileMode.CLAMP));
    canvas.drawCircle(350, 202, 198, p);
    p.setShader(null);
    Bitmap b = BitmapFactory.decodeResource(c.getResources(), R.drawable.luna);
    int[] pix = new int[620 * 620];
    b.getPixels(pix, 0, 620, 0, 0, 620, 620);
    double sa = sin(a), ca = cos(a);
    for (int j = 0; j < pix.length; j++) {
      if (pix[j] == 0) continue;
      double x = (j % 620 - 310) / 310., y = (j / 620 - 310) / 310.;
      double z = sqrt(max(0, 1 - x * x - y * y));
      double t = .19 + .86 * min(1, pow(max(0, x * sa - z * ca), .32));
      int q = pix[j];
      pix[j] =
          Color.rgb(
              min(255, (int) (Color.red(q) * t)),
              min(255, (int) (Color.green(q) * t) + 4),
              min(255, (int) (Color.blue(q) * t) + 16));
    }
    Bitmap globe = Bitmap.createBitmap(pix, 620, 620, Bitmap.Config.ARGB_8888);
    canvas.drawBitmap(globe, null, new Rect(191, 43, 509, 361), p);
    p.setColor(Color.WHITE);
    p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(46);
    p.setShadowLayer(8, 1, 3, 0xff070c29);
    canvas.drawText(name, 350, 456, p);
    p.setTextSize(33);
    p.setColor(0xffffe5c4);
    canvas.drawText(
        mode == 0
            ? "照亮约  " + round(50 * (1 - ca)) + " %"
            : String.format(java.util.Locale.CHINA, "月龄约  %.1f 天", a * 29.53059 / (2 * PI)),
        350,
        515,
        p);
    return out;
  }
}
