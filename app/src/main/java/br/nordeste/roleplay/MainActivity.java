package br.nordeste.roleplay;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String SERVER = "179.198.105.167:7714";
    private static final String JOIN_URL = "https://resa-mp.com/join?host=179.198.105.167&port=7714";
    private static final String RESA_PACKAGE = "com.alyn.resamp";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(64, 64, 64, 64);
        root.setBackgroundColor(Color.parseColor("#0B1410"));

        TextView rn = text("RN", 72, "#00E676", true);
        TextView title = text("NORDESTE", 40, "#00E676", true);
        TextView sub = text("R O L E P L A Y", 20, "#FFFFFF", true);
        TextView info = text("Android e PC\n" + SERVER, 16, "#B9CFC2", false);
        info.setPadding(0, 32, 0, 48);

        Button play = button("JOGAR", "#00C853", "#04120A");
        play.setOnClickListener(v -> play());

        Button copy = button("COPIAR IP DO SERVIDOR", "#16241C", "#FFFFFF");
        copy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Nordeste RolePlay", SERVER));
            Toast.makeText(this, "IP copiado: " + SERVER, Toast.LENGTH_LONG).show();
        });

        Button install = button("INSTALAR O ReSA MULTIPLAYER", "#16241C", "#FFFFFF");
        install.setOnClickListener(v -> openUrl("https://resa-mp.com"));

        TextView footer = text("Desenvolvido por LeoSena", 13, "#7FA08C", false);
        footer.setPadding(0, 48, 0, 0);

        root.addView(rn);
        root.addView(title);
        root.addView(sub);
        root.addView(info);
        root.addView(play);
        root.addView(copy);
        root.addView(install);
        root.addView(footer);
        setContentView(root);
    }

    private void play() {
        if (!isInstalled(RESA_PACKAGE)) {
            Toast.makeText(this, "Instale o ReSA Multiplayer primeiro. IP copiado!", Toast.LENGTH_LONG).show();
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Nordeste RolePlay", SERVER));
            openUrl("https://resa-mp.com");
            return;
        }
        // Deep link oficial do ReSA: abre o cliente com o servidor no card de jogar.
        openUrl(JOIN_URL);
    }

    private boolean isInstalled(String pkg) {
        try {
            getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Nao foi possivel abrir. IP: " + SERVER, Toast.LENGTH_LONG).show();
        }
    }

    private TextView text(String s, int size, String color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(Color.parseColor(color));
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button button(String s, String bg, String fg) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(18);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(Color.parseColor(fg));
        b.setBackgroundColor(Color.parseColor(bg));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 160);
        lp.setMargins(0, 16, 0, 16);
        b.setLayoutParams(lp);
        return b;
    }
}
