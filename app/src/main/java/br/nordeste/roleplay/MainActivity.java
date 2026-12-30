package br.nordeste.roleplay;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

/**
 * Nordeste RolePlay v2.4.4
 * Abas visíveis: INÍCIO (status do servidor + notícias/regras + JOGAR)
 *       e LOJA (WebView). Área restrita só surge na barra, neste aparelho,
 *       depois do gesto secreto; continua com login por senha.
 * Nenhuma chave/segredo no APK: só endereços públicos.
 */
public class MainActivity extends Activity {

    private static final String SERVER = "179.198.105.167:7714";
    private static final String JOIN_URL = "https://resa-mp.com/join?host=179.198.105.167&port=7714";
    private static final String RESA_PACKAGE = "com.alyn.resamp";
    private static final String STATUS_URL = "https://nordeste-roleplay.vercel.app/api/status";
    private static final String LOJA_URL = "https://nordeste-roleplay.vercel.app/loja";
    private static final String PAINEL_URL = "https://nordeste-roleplay.vercel.app/admin";
    private static final String APP_URL = "https://nordeste-roleplay.vercel.app/api/app";
    private static final String IMOVEIS_URL = "https://nordeste-roleplay.vercel.app/api/imoveis";

    // Identidade oficial: laranja/amarelo (por do sol) sobre preto.
    private static final int BG = Color.parseColor("#0A0705");
    private static final int CARD = Color.parseColor("#17100A");
    private static final int BORDA = Color.parseColor("#3A2410");
    private static final int GREEN = Color.parseColor("#FF8A00"); // laranja
    private static final int GREEN_DARK = Color.parseColor("#E65100");
    private static final int AMARELO = Color.parseColor("#FFC400");
    private static final int TEXT = Color.parseColor("#FFF6EC");
    private static final int MUTED = Color.parseColor("#D8BFA5");
    private static final int FAINT = Color.parseColor("#A9825F");
    private static final int RED = Color.parseColor("#FF5252");
    private static final int YELLOW = Color.parseColor("#FFD740");

    private static final int TAB_HOME = 0;
    private static final int TAB_LOJA = 1;
    private static final int TAB_RANKING = 2;
    private static final int TAB_ORGS = 3;
    private static final int TAB_IMOVEIS = 4;
    private static final int TAB_EVENTOS = 5;
    private static final int TAB_BUGS = 6;
    private static final int TAB_SISTEMAS = 7;
    private static final int TAB_PAINEL = 8;

    private int currentTab = TAB_HOME;
    private View homeView;
    private LinearLayout rankingCol;
    private LinearLayout eventosCol;
    private LinearLayout orgsCol;
    private LinearLayout imoveisCol;
    private View rankingView;
    private View eventosView;
    private View orgsView;
    private View imoveisView;
    private View bugsView;
    private View sistemasView;
    private WebTab lojaTab;
    private WebTab painelTab;
    private Button[] tabButtons;
    private boolean painelDesbloqueado = false;
    private TextView statusTitle;
    private TextView statusDetail;
    private boolean statusLoading = false;
    private int logoTaps = 0;
    private long logoTapWindowStart = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        painelDesbloqueado = getSharedPreferences("nordeste", MODE_PRIVATE)
                .getBoolean("painel_desbloqueado", false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        FrameLayout content = new FrameLayout(this);
        content.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        homeView = buildHome();
        rankingView = buildRanking();
        orgsView = buildOrgs();
        imoveisView = buildImoveis();
        eventosView = buildEventos();
        bugsView = buildBugs();
        sistemasView = buildSistemas();
        lojaTab = new WebTab(LOJA_URL);
        painelTab = new WebTab(PAINEL_URL);
        content.addView(homeView);
        content.addView(rankingView);
        content.addView(orgsView);
        content.addView(imoveisView);
        content.addView(eventosView);
        content.addView(bugsView);
        content.addView(sistemasView);
        content.addView(lojaTab.root);
        content.addView(painelTab.root);
        root.addView(content);
        root.addView(buildTabBar());

        setContentView(root);
        showTab(TAB_HOME);
        refreshStatus();
    }

    // ------------------------------------------------------------------ abas

    private LinearLayout buildTabBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Color.parseColor("#120B06"));
        bar.setPadding(dp(2), dp(8), dp(2), dp(8));

        // Ícone em cima, nome embaixo numa linha só: nome ao lado do ícone
        // quebrava no meio (INÍCI/O, LOJ/A, PAIN/EL). Com SISTEMAS são 9
        // abas (8 visíveis p/ player; PAINEL só neste aparelho), então
        // fonte menor e margens mínimas p/ SISTEMAS caber inteiro.
        String[] labels = {"⌂\nINÍCIO", "★\nLOJA", "🏆\nRANK", "🏴\nORGS", "🏠\nIMOVEIS", "🎉\nEVENTOS", "🐞\nBUGS", "📋\nSISTEMAS", "⚙\nPAINEL"};
        tabButtons = new Button[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int tab = i;
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setTextSize(7f);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setAllCaps(false);
            b.setMaxLines(2);
            b.setEllipsize(null);
            b.setLetterSpacing(0f);
            b.setIncludeFontPadding(false);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(0, dp(4), 0, dp(4));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
            lp.setMargins(dp(1), 0, dp(1), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> showTab(tab));
            if (i == TAB_PAINEL && !painelDesbloqueado) b.setVisibility(View.GONE);
            tabButtons[i] = b;
            bar.addView(b);
        }
        return bar;
    }

    private void showTab(int tab) {
        currentTab = tab;
        homeView.setVisibility(tab == TAB_HOME ? View.VISIBLE : View.GONE);
        rankingView.setVisibility(tab == TAB_RANKING ? View.VISIBLE : View.GONE);
        orgsView.setVisibility(tab == TAB_ORGS ? View.VISIBLE : View.GONE);
        imoveisView.setVisibility(tab == TAB_IMOVEIS ? View.VISIBLE : View.GONE);
        if (tab == TAB_IMOVEIS) refreshImoveis();
        eventosView.setVisibility(tab == TAB_EVENTOS ? View.VISIBLE : View.GONE);
        bugsView.setVisibility(tab == TAB_BUGS ? View.VISIBLE : View.GONE);
        sistemasView.setVisibility(tab == TAB_SISTEMAS ? View.VISIBLE : View.GONE);
        if (tab == TAB_BUGS) refreshMeusBugs();
        if (tab == TAB_RANKING || tab == TAB_ORGS || tab == TAB_EVENTOS) refreshAppData();
        lojaTab.root.setVisibility(tab == TAB_LOJA ? View.VISIBLE : View.GONE);
        painelTab.root.setVisibility(tab == TAB_PAINEL ? View.VISIBLE : View.GONE);
        if (tab == TAB_LOJA) lojaTab.ensureLoaded();
        if (tab == TAB_PAINEL) painelTab.ensureLoaded();
        for (int i = 0; i < tabButtons.length; i++) {
            boolean active = i == tab;
            tabButtons[i].setBackground(rounded(active ? GREEN_DARK : CARD, dp(12)));
            tabButtons[i].setTextColor(active ? Color.parseColor("#1A0D00") : MUTED);
        }
    }

    @Override
    public void onBackPressed() {
        WebTab active = currentTab == TAB_LOJA ? lojaTab
                : currentTab == TAB_PAINEL ? painelTab : null;
        if (active != null && active.webView.canGoBack()) {
            active.webView.goBack();
        } else if (currentTab != TAB_HOME) {
            showTab(TAB_HOME);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        lojaTab.destroy();
        painelTab.destroy();
        super.onDestroy();
    }

    // ---------------------------------------------------------------- inicio

    private View buildHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(col);

        // Logo oficial (laranja/preto). O gesto secreto continua nela:
        // 7 toques rapidos abrem a area restrita neste aparelho.
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        logo.setAdjustViewBounds(true);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(248), dp(248));
        logoLp.gravity = Gravity.CENTER_HORIZONTAL;
        logo.setLayoutParams(logoLp);
        logo.setOnClickListener(v -> onLogoTap());
        col.addView(logo);
        TextView sub = text("Android e PC  •  " + SERVER, 14, MUTED, false, Gravity.CENTER);
        sub.setPadding(0, dp(10), 0, dp(20));
        col.addView(sub);

        LinearLayout statusCard = card();
        statusTitle = text("● Consultando o servidor...", 17, YELLOW, true, Gravity.CENTER);
        statusDetail = text(SERVER, 14, MUTED, false, Gravity.CENTER);
        statusDetail.setPadding(0, dp(6), 0, dp(10));
        Button refresh = button("ATUALIZAR STATUS", CARD, GREEN, 14);
        refresh.setOnClickListener(v -> refreshStatus());
        statusCard.addView(statusTitle);
        statusCard.addView(statusDetail);
        statusCard.addView(refresh);
        col.addView(statusCard);

        Button play = button("▶  JOGAR AGORA", GREEN_DARK, Color.parseColor("#1A0D00"), 22);
        play.setBackground(gradienteLaranja());
        play.setOnClickListener(v -> play());
        col.addView(play);

        // Grade personalizada 2x2 de atalhos.
        LinearLayout grade1 = new LinearLayout(this);
        grade1.setOrientation(LinearLayout.HORIZONTAL);
        grade1.addView(tile("⧉", "COPIAR IP", SERVER, v -> copyIp(true)));
        grade1.addView(tile("★", "LOJA VIP", "VIP, Socio e coins", v -> showTab(TAB_LOJA)));
        col.addView(grade1);
        LinearLayout grade2 = new LinearLayout(this);
        grade2.setOrientation(LinearLayout.HORIZONTAL);
        grade2.addView(tile("⬇", "INSTALAR ReSA", "Cliente Android", v -> openUrl("https://resa-mp.com")));
        grade2.addView(tile("🏴", "ORGS", "Facções e governo", v -> showTab(TAB_ORGS)));
        col.addView(grade2);
        LinearLayout grade3 = new LinearLayout(this);
        grade3.setOrientation(LinearLayout.HORIZONTAL);
        grade3.addView(tile("🐞", "RELATAR BUG", "Achou um bug? Conta pra gente", v -> showTab(TAB_BUGS)));
        grade3.addView(tile("💬", "DISCORD", "Comunidade oficial", v -> openUrl("https://discord.gg/FQd7NThRRt")));
        col.addView(grade3);
        LinearLayout grade4 = new LinearLayout(this);
        grade4.setOrientation(LinearLayout.HORIZONTAL);
        grade4.addView(tile("🏠", "IMOVEIS", "Casas à venda", v -> showTab(TAB_IMOVEIS)));
        grade4.addView(tile("🎉", "EVENTOS", "Missões e eventos", v -> showTab(TAB_EVENTOS)));
        col.addView(grade4);
        LinearLayout grade5 = new LinearLayout(this);
        grade5.setOrientation(LinearLayout.HORIZONTAL);
        grade5.addView(tile("📋", "SISTEMAS", "Tudo que o servidor tem", v -> showTab(TAB_SISTEMAS)));
        grade5.addView(tile("🏆", "RANKING", "Top jogadores", v -> showTab(TAB_RANKING)));
        col.addView(grade5);

        col.addView(sectionTitle("NOTÍCIAS"));
        for (String[] noticia : Conteudo.NOTICIAS) {
            LinearLayout c = card();
            c.addView(text(noticia[0], 16, GREEN, true, Gravity.START));
            TextView body = text(noticia[1], 14, MUTED, false, Gravity.START);
            body.setPadding(0, dp(6), 0, 0);
            c.addView(body);
            col.addView(c);
        }

        col.addView(sectionTitle("REGRAS"));
        LinearLayout rules = card();
        for (int i = 0; i < Conteudo.REGRAS.length; i++) {
            TextView r = text((i + 1) + ". " + Conteudo.REGRAS[i], 14, MUTED, false, Gravity.START);
            r.setPadding(0, i == 0 ? 0 : dp(8), 0, 0);
            rules.addView(r);
        }
        col.addView(rules);

        TextView footer = text("Desenvolvido por LeoSena  •  v2.4.4", 12, FAINT, false, Gravity.CENTER);
        footer.setPadding(0, dp(24), 0, 0);
        col.addView(footer);

        return scroll;
    }

    /** Acesso restrito: 7 toques rápidos no logo RN. Sem texto visível. */
    private void onLogoTap() {
        long now = SystemClock.elapsedRealtime();
        if (now - logoTapWindowStart > 4000L) {
            logoTapWindowStart = now;
            logoTaps = 0;
        }
        logoTaps++;
        if (logoTaps >= 7) {
            logoTaps = 0;
            logoTapWindowStart = 0L;
            desbloquearPainel();
            showTab(TAB_PAINEL);
        }
    }

    /** Depois do gesto, o botão PAINEL fica na barra só neste aparelho. */
    private void desbloquearPainel() {
        painelDesbloqueado = true;
        getSharedPreferences("nordeste", MODE_PRIVATE).edit()
                .putBoolean("painel_desbloqueado", true).apply();
        if (tabButtons != null && tabButtons[TAB_PAINEL] != null) {
            tabButtons[TAB_PAINEL].setVisibility(View.VISIBLE);
        }
    }

    // ---------------------------------------------------------------- status

    private void refreshStatus() {
        if (statusLoading) return;
        statusLoading = true;
        statusTitle.setText("● Consultando o servidor...");
        statusTitle.setTextColor(YELLOW);
        new Thread(() -> {
            String body = httpGet(STATUS_URL);
            runOnUiThread(() -> {
                statusLoading = false;
                if (isFinishing() || isDestroyed()) return;
                if (body == null) {
                    showStatusFallback();
                } else {
                    try {
                        showStatus(new JSONObject(body));
                    } catch (Exception e) {
                        showStatusFallback();
                    }
                }
            });
        }).start();
    }

    /** Aceita os formatos comuns de /api/status sem quebrar se um campo faltar. */
    private void showStatus(JSONObject json) {
        boolean online = json.optBoolean("online", true);
        if (!online) {
            statusTitle.setText("● SERVIDOR OFFLINE");
            statusTitle.setTextColor(RED);
            statusDetail.setText("O servidor está fora do ar no momento.\n" + SERVER);
            return;
        }

        int players = -1;
        int maxPlayers = -1;
        Object p = json.opt("players");
        if (p instanceof JSONObject) {
            JSONObject po = (JSONObject) p;
            players = firstInt(po, "online", "current", "count", "players");
            maxPlayers = firstInt(po, "max", "maxPlayers", "slots", "total");
        } else if (p instanceof Number) {
            players = ((Number) p).intValue();
        }
        if (players < 0) players = firstInt(json, "playersOnline", "onlinePlayers", "playerCount");
        if (maxPlayers < 0) maxPlayers = firstInt(json, "maxPlayers", "maxplayers", "slots", "max");

        String hostname = firstString(json, "hostname", "name", "serverName");
        String gamemode = firstString(json, "gamemode", "mode", "gameMode");

        statusTitle.setText("● SERVIDOR ONLINE");
        statusTitle.setTextColor(GREEN);

        StringBuilder detail = new StringBuilder();
        if (!hostname.isEmpty()) detail.append(hostname).append("\n");
        if (players >= 0 && maxPlayers > 0) {
            detail.append("Jogadores: ").append(players).append(" / ").append(maxPlayers).append("\n");
        } else if (players >= 0) {
            detail.append("Jogadores online: ").append(players).append("\n");
        }
        if (!gamemode.isEmpty()) detail.append(gamemode).append("\n");
        detail.append(SERVER);
        statusDetail.setText(detail.toString());
    }

    /** Sem resposta da API: mostra o IP e mantém o botao JOGAR funcionando. */
    private void showStatusFallback() {
        statusTitle.setText("● STATUS INDISPONÍVEL");
        statusTitle.setTextColor(YELLOW);
        statusDetail.setText("Não foi possível consultar agora.\n"
                + "Você ainda pode tocar em JOGAR.\n" + SERVER);
    }

    private String httpGet(String url) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "NordesteRolePlay/2.4.4 (Android)");
            if (conn.getResponseCode() != 200) return null;
            try (InputStream in = conn.getInputStream();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(in, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                return sb.toString();
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private int firstInt(JSONObject json, String... keys) {
        for (String k : keys) {
            if (json.has(k) && !json.isNull(k)) return json.optInt(k, -1);
        }
        return -1;
    }

    private String firstString(JSONObject json, String... keys) {
        for (String k : keys) {
            String v = json.optString(k, "").trim();
            if (!v.isEmpty() && !"null".equals(v)) return v;
        }
        return "";
    }

    // ----------------------------------------------------------------- jogar

    private void play() {
        if (!isInstalled(RESA_PACKAGE)) {
            Toast.makeText(this, "Instale o ReSA Multiplayer primeiro. IP copiado!",
                    Toast.LENGTH_LONG).show();
            copyIp(false);
            openUrl("https://resa-mp.com");
            return;
        }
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

    private void copyIp(boolean toast) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Nordeste RolePlay", SERVER));
        if (toast) Toast.makeText(this, "IP copiado: " + SERVER, Toast.LENGTH_LONG).show();
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir. IP: " + SERVER, Toast.LENGTH_LONG).show();
        }
    }

    // ------------------------------------------------ ranking/missoes/eventos
    private View scrollCol(LinearLayout col){
        ScrollView sc=new ScrollView(this); sc.setBackgroundColor(BG);
        col.setOrientation(LinearLayout.VERTICAL); col.setPadding(dp(20),dp(28),dp(20),dp(28));
        sc.addView(col); return sc;
    }
    private View buildRanking(){
        rankingCol=new LinearLayout(this);
        View v=scrollCol(rankingCol);
        rankingCol.addView(text("🏆 RANKING",24,GREEN,true,Gravity.CENTER));
        rankingCol.addView(text("Carregando jogadores...",14,MUTED,false,Gravity.CENTER));
        return v;
    }
    private View buildOrgs(){
        orgsCol=new LinearLayout(this);
        View v=scrollCol(orgsCol);
        orgsCol.addView(text("🏴 ORGANIZAÇÕES",24,GREEN,true,Gravity.CENTER));
        orgsCol.addView(text("Carregando organizações...",14,MUTED,false,Gravity.CENTER));
        return v;
    }
    // Aba SISTEMAS (v2.4.4): lista completa do que o servidor tem,
    // mesma do canal 📋┇sistemas do Discord (Conteudo.SISTEMAS).
    private View buildSistemas(){
        LinearLayout col=new LinearLayout(this);
        View v=scrollCol(col);
        col.addView(text("📋 SISTEMAS",24,GREEN,true,Gravity.CENTER));
        TextView sub=text("Tudo que o Nordeste RolePlay tem",13,FAINT,false,Gravity.CENTER);
        sub.setPadding(0,dp(4),0,dp(16)); col.addView(sub);
        for(String[] categoria : Conteudo.SISTEMAS){
            col.addView(infoCard(categoria[0], categoria[1]));
        }
        Button jogar=button("▶  JOGAR AGORA",GREEN_DARK,Color.parseColor("#1A0D00"),18);
        jogar.setOnClickListener(vv->play()); col.addView(jogar);
        return v;
    }
    private View buildEventos(){
        eventosCol=new LinearLayout(this);
        View v=scrollCol(eventosCol);
        eventosCol.addView(text("🎉 EVENTOS",24,GREEN,true,Gravity.CENTER));
        eventosCol.addView(text("Carregando eventos e missões...",14,MUTED,false,Gravity.CENTER));
        return v;
    }
    private boolean appLoading=false;
    private void refreshAppData(){
        if(appLoading) return; appLoading=true;
        new Thread(()->{
            String body=httpGet(APP_URL);
            runOnUiThread(()->{ appLoading=false; renderAppData(body); });
        }).start();
    }
    private LinearLayout infoCard(String titulo,String corpo){
        LinearLayout c=card();
        c.addView(text(titulo,16,GREEN,true,Gravity.START));
        TextView b=text(corpo,14,MUTED,false,Gravity.START); b.setPadding(0,dp(6),0,0); c.addView(b);
        return c;
    }
    private void renderAppData(String body){
        JSONObject json=null;
        try{ if(body!=null) json=new JSONObject(body); }catch(Exception ignored){}
        rankingCol.removeAllViews();
        rankingCol.addView(text("🏆 RANKING",24,GREEN,true,Gravity.CENTER));
        TextView sub=text("Top jogadores por nível",13,FAINT,false,Gravity.CENTER);
        sub.setPadding(0,dp(4),0,dp(16)); rankingCol.addView(sub);
        JSONArray ranking=json!=null?json.optJSONArray("ranking"):null;
        if(ranking==null||ranking.length()==0){
            rankingCol.addView(infoCard("Ainda sem ranking","Entre no servidor e jogue para aparecer aqui. O ranking atualiza sozinho."));
        } else {
            String[] medal={"🥇","🥈","🥉"};
            for(int i=0;i<ranking.length();i++){
                JSONObject j=ranking.optJSONObject(i); if(j==null) continue;
                String pos=i<3?medal[i]:((i+1)+"º");
                String online=j.optBoolean("online")?"  🟢 online":"";
                rankingCol.addView(infoCard(pos+"  "+j.optString("nick","Jogador"),
                    "Nível "+j.optInt("nivel",0)+(j.optInt("vip",0)>0?"  •  ⭐ VIP":"")+online));
            }
        }
        rankingCol.addView(sectionTitle("🎯 MISSÕES DIÁRIAS"));
        JSONArray missoes=json!=null?json.optJSONArray("missoes"):null;
        if(missoes==null||missoes.length()==0){
            rankingCol.addView(infoCard("Missões de hoje","Trabalhe, participe de um evento e ajude um jogador novo. Volte amanhã para novas missões!"));
        } else for(int i=0;i<missoes.length();i++){
            JSONObject m=missoes.optJSONObject(i); if(m==null) continue;
            rankingCol.addView(infoCard(m.optString("titulo","Missão"),
                m.optString("descricao","")+"\n🎁 Recompensa: "+m.optString("recompensa","")));
        }
        Button jogar=button("▶  JOGAR AGORA",GREEN_DARK,Color.parseColor("#1A0D00"),18);
        jogar.setOnClickListener(v->play()); rankingCol.addView(jogar);
        renderOrgs(json);
        eventosCol.removeAllViews();
        eventosCol.addView(text("🎉 EVENTOS",24,GREEN,true,Gravity.CENTER));
        TextView esub=text("Como funcionam os eventos do Nordeste",13,FAINT,false,Gravity.CENTER);
        esub.setPadding(0,dp(4),0,dp(16)); eventosCol.addView(esub);
        JSONArray proximos=json!=null?json.optJSONArray("eventos"):null;
        if(proximos!=null&&proximos.length()>0){
            eventosCol.addView(sectionTitle("📅 PRÓXIMOS EVENTOS"));
            for(int i=0;i<proximos.length();i++){
                JSONObject e=proximos.optJSONObject(i); if(e==null) continue;
                String ini=e.optString("inicio","");
                eventosCol.addView(infoCard(e.optString("titulo","Evento"),
                    e.optString("descricao","")+"\n🕐 "+ini.replace("T"," ").substring(0,Math.min(16,ini.length()))));
            }
        }
        eventosCol.addView(sectionTitle("❓ COMO PARTICIPAR"));
        JSONArray info=json!=null?json.optJSONArray("eventos_info"):null;
        if(info==null||info.length()==0){
            eventosCol.addView(infoCard("🏁 Corrida / 🙈 Esconde-Esconde / 🚗 Bate-Bate / 🔫 Mata-Mata",
                "Quando a staff abrir um evento, digite /evento no jogo para entrar.\n🎁 Prêmios em dinheiro e respeito."));
            eventosCol.addView(infoCard("⚔️ Guerra de Território",
                "Organizações disputam territórios. Só membros das organizações envolvidas participam."));
        } else for(int i=0;i<info.length();i++){
            JSONObject e=info.optJSONObject(i); if(e==null) continue;
            eventosCol.addView(infoCard(e.optString("titulo","Evento"),
                "🕐 Quando: "+e.optString("quando","")+"\n▶ Como entrar: "+e.optString("como","")+"\n🎁 Prêmio: "+e.optString("premio","")));
        }
        Button jogar2=button("▶  JOGAR AGORA",GREEN_DARK,Color.parseColor("#1A0D00"),18);
        jogar2.setOnClickListener(v->play()); eventosCol.addView(jogar2);
    }

    /** Aba ORGS: governamentais + facções (inclui org manual do painel,
     *  sem Discord, igual às outras) vindas de /api/app (campo orgs). */
    private void renderOrgs(JSONObject json){
        orgsCol.removeAllViews();
        orgsCol.addView(text("🏴 ORGANIZAÇÕES",24,GREEN,true,Gravity.CENTER));
        TextView osub=text("Governo e facções • especialidade única por facção",13,FAINT,false,Gravity.CENTER);
        osub.setPadding(0,dp(4),0,dp(16)); orgsCol.addView(osub);
        JSONArray orgs=json!=null?json.optJSONArray("orgs"):null;
        if(orgs==null&&json!=null) orgs=json.optJSONArray("organizacoes");
        java.util.List<JSONObject> govs=new java.util.ArrayList<>();
        java.util.List<JSONObject> faccoes=new java.util.ArrayList<>();
        if(orgs!=null) for(int i=0;i<orgs.length();i++){
            JSONObject o=orgs.optJSONObject(i); if(o==null) continue;
            String nome=firstString(o,"nome","org_nome"); if(nome.isEmpty()) continue;
            String tipo=firstString(o,"tipo").toLowerCase();
            if(tipo.contains("gov")) govs.add(o); else faccoes.add(o);
        }
        if(govs.isEmpty()&&faccoes.isEmpty()){
            orgsCol.addView(infoCard("Ainda sem organizações",
                "As organizações aparecem aqui quando o servidor reportar. "
                + "Quer criar a sua facção? Veja abaixo como funciona."));
        }
        if(!govs.isEmpty()){
            orgsCol.addView(sectionTitle("🏛️ GOVERNAMENTAIS"));
            for(JSONObject o:govs) orgsCol.addView(orgCard(o,"🏛️"));
        }
        if(!faccoes.isEmpty()){
            orgsCol.addView(sectionTitle("🏴 FACÇÕES DOS PLAYERS"));
            for(JSONObject o:faccoes) orgsCol.addView(orgCard(o,"🏴"));
        }
        orgsCol.addView(sectionTitle("➕ COMO CRIAR / LIDERAR"));
        orgsCol.addView(infoCard("🏴 Criar sua facção",
            "No Discord oficial, use /faccao criar e preencha o formulário sério "
            + "(nome, TAG, cor, especialidade única obrigatória — Armas, Tráfico, "
            + "Desmanche, Assaltos, Contrabando, Lavagem de dinheiro... — história, "
            + "objetivo e no mínimo 3 membros iniciais além de você). Se a "
            + "especialidade já tiver dona, o bot avisa e bloqueia. "
            + "A staff analisa e aprova — nunca é automático. Aprovado: cargo e canal "
            + "privado no Discord, tag no jogo e /base para criar a base onde escolher."));
        orgsCol.addView(infoCard("🏛️ Liderar uma governamental",
            "No Discord, /gov lider ou /gov sublider e escolha a organização "
            + "(polícia, SAMU, bombeiros, prefeitura...). Responda às perguntas dela "
            + "e aguarde a decisão da staff."));
        Button discord=button("💬 ABRIR DISCORD OFICIAL",GREEN_DARK,Color.parseColor("#1A0D00"),16);
        discord.setOnClickListener(v->openUrl("https://discord.gg/FQd7NThRRt"));
        orgsCol.addView(discord);
        Button jogar3=button("▶  JOGAR AGORA",GREEN_DARK,Color.parseColor("#1A0D00"),18);
        jogar3.setOnClickListener(v->play()); orgsCol.addView(jogar3);
    }
    private LinearLayout orgCard(JSONObject o,String emoji){
        String nome=firstString(o,"nome","org_nome");
        String tag=firstString(o,"tag"); // firstString ignora JSON null ("null")
        String lider=firstString(o,"lider","lider_nick");
        int membros=o.optInt("membros",o.optInt("membros_total",o.optInt("total_membros",0)));
        boolean base=o.optBoolean("base",o.optBoolean("tem_base",false))
            || (o.opt("base") instanceof JSONObject)
            || (o.has("base_x")&&!o.isNull("base_x"));
        String titulo=emoji+" "+(tag.isEmpty()?"":"["+tag+"] ")+nome;
        StringBuilder corpo=new StringBuilder();
        corpo.append(lider.isEmpty()?"Sem líder no momento":"👑 Líder: "+lider);
        if(membros>0) corpo.append("\n👥 ").append(membros).append(" membro(s)");
        if(base) corpo.append("\n🏠 Base criada");
        // Registro da org (backend v12): só mostra o que a API trouxer.
        String especialidade=textoEspecialidadeOrg(o);
        if(!especialidade.isEmpty()) corpo.append("\n").append(especialidade);
        String risco=textoRiscoOrg(o);
        if(!risco.isEmpty()) corpo.append("\n").append(risco);
        String atividade=textoAtividadeOrg(o);
        if(!atividade.isEmpty()) corpo.append("\n").append(atividade);
        LinearLayout c=card();
        TextView tit=text(titulo,16,corOrg(o),true,Gravity.START);
        c.addView(tit);
        TextView b=text(corpo.toString(),14,MUTED,false,Gravity.START);
        b.setPadding(0,dp(6),0,0); c.addView(b);
        return c;
    }

    private String semAcentoLower(String texto){
        return Normalizer.normalize(texto==null?"":texto,Normalizer.Form.NFD)
            .replaceAll("\\p{M}","").toLowerCase();
    }
    /** Especialidade única da facção (texto do backend ou objeto). */
    private String textoEspecialidadeOrg(JSONObject o){
        String esp="";
        Object bruto=o.opt("especialidade");
        if(bruto instanceof JSONObject){
            JSONObject e=(JSONObject)bruto;
            esp=firstString(e,"rotulo","nome","backend","slug","especialidade");
        } else if(bruto instanceof String){
            esp=((String)bruto).trim();
        }
        if(esp.isEmpty()||"null".equals(esp)) esp=firstString(o,"especializacao");
        if(esp.isEmpty()) return "";
        String chave=semAcentoLower(esp);
        String emoji="🎯";
        if(chave.contains("arma")) emoji="🔫";
        else if(chave.contains("trafico")||chave.contains("droga")) emoji="💊";
        else if(chave.contains("desmanche")) emoji="🔧";
        else if(chave.contains("assalto")) emoji="🥷";
        else if(chave.contains("contrabando")) emoji="📦";
        else if(chave.contains("lavagem")) emoji="🧺";
        else if(chave.contains("sequestro")) emoji="🎭";
        else if(chave.contains("protecao")||chave.contains("extorsao")) emoji="🛡️";
        else if(chave.contains("falsifica")) emoji="🪪";
        else if(chave.contains("jogo")||chave.contains("aposta")) emoji="🎲";
        else if(chave.contains("corrida")) emoji="🏎️";
        else if(chave.contains("roubo de veiculo")) emoji="🚗";
        else if(chave.contains("hacker")) emoji="💻";
        else if(chave.contains("motoclube")) emoji="🏍️";
        return emoji+" Especialidade: "+esp;
    }
    /** Risco do backend v12: {nivel:0-5, rotulo}; "Sem risco" some. */
    private String textoRiscoOrg(JSONObject o){
        Object bruto=o.opt("risco");
        String rotulo=""; int nivel=-1;
        if(bruto instanceof JSONObject){
            JSONObject r=(JSONObject)bruto;
            rotulo=firstString(r,"rotulo","texto");
            nivel=r.optInt("nivel",-1);
            if(rotulo.isEmpty()&&nivel>=0){
                String[] rotulos={"Sem risco","Baixo","Moderado","Alto","Muito alto","Crítico"};
                rotulo=rotulos[Math.min(nivel,5)];
            }
        } else if(bruto instanceof String){
            rotulo=((String)bruto).trim();
        } else if(bruto instanceof Number){
            nivel=((Number)bruto).intValue();
            String[] rotulos={"Sem risco","Baixo","Moderado","Alto","Muito alto","Crítico"};
            if(nivel>=0) rotulo=rotulos[Math.min(nivel,5)];
        }
        if(rotulo.isEmpty()||"null".equals(rotulo)
            ||semAcentoLower(rotulo).startsWith("sem risco")) return "";
        String emoji=nivel>=4?"🔴":nivel==3?"🟠":nivel==2?"🟡":nivel>=0?"🟢":"⚠️";
        return emoji+" Risco: "+rotulo+(nivel>=0?" (nível "+nivel+"/5)":"");
    }
    /** Atividade do backend v12: {ultima_atividade, membros_online}. */
    private String textoAtividadeOrg(JSONObject o){
        Object bruto=o.opt("atividade");
        String ultima=""; int online=0;
        if(bruto instanceof JSONObject){
            JSONObject a=(JSONObject)bruto;
            ultima=firstString(a,"ultima_atividade","ultima","atualizado_em");
            online=a.optInt("membros_online",a.optInt("online",0));
            if(ultima.isEmpty()){
                String texto=firstString(a,"descricao","resumo","texto","nivel");
                if(!texto.isEmpty()&&online<=0) return "📈 "+texto;
                ultima=texto;
            }
        } else if(bruto instanceof String){
            ultima=((String)bruto).trim();
        }
        if(ultima.isEmpty()) ultima=firstString(o,"ultima_atividade");
        StringBuilder sb=new StringBuilder();
        if(online>0) sb.append("🟢 ").append(online).append(" online");
        if(!ultima.isEmpty()&&!"null".equals(ultima)){
            if(sb.length()>0) sb.append(" • ");
            sb.append("📈 ");
            // ISO 2026-12-28T10:00... -> 28/12 10:00
            if(ultima.length()>=16&&ultima.charAt(4)=='-'&&ultima.charAt(7)=='-'){
                sb.append("última atividade ")
                  .append(ultima.substring(8,10)).append("/")
                  .append(ultima.substring(5,7)).append(" ")
                  .append(ultima.substring(11,16));
            } else sb.append(ultima);
        }
        return sb.toString();
    }
    /** Cor da org: "#RRGGBB" ou decimal; sem cor válida usa o laranja. */
    private int corOrg(JSONObject o){
        try{
            Object cor=o.opt("cor");
            if(cor instanceof Number){
                int v=((Number)cor).intValue();
                if(v>0) return Color.rgb((v>>16)&0xFF,(v>>8)&0xFF,v&0xFF);
            } else if(cor instanceof String){
                String s=((String)cor).trim();
                if(s.matches("#?[0-9a-fA-F]{6}"))
                    return Color.parseColor(s.startsWith("#")?s:"#"+s);
            }
            int dec=o.optInt("cor_decimal",0);
            if(dec>0) return Color.rgb((dec>>16)&0xFF,(dec>>8)&0xFF,dec&0xFF);
        }catch(Exception ignored){}
        return GREEN;
    }

    // ----------------------------------------------------------- imoveis
    // Aba IMOVEIS (v2.4.3): vitrine das casas à venda (do servidor e de
    // jogador via agência, selo 🤝 quando agencia=true). Visita e compra são
    // DENTRO do jogo, na imobiliária da praia de LS (/gps Imobiliaria);
    // o app não vende casa. Leitura defensiva (backend em evolução):
    // 1º campo imoveis/casas de /api/app; se vier vazio/ausente, tenta
    // /api/imoveis (array direto ou objeto). Campos com nomes alternativos
    // (preco/valor, bairro/zona, id/id_item, interior, posicao/endereco,
    // faixa/categoria; detalhes aninhado do reporte de gestão também vale).
    private static final String[] FAIXAS = {"POPULAR", "MEDIA", "LUXO", "MANSAO"};
    private static final String[] FAIXAS_ROTULO = {"Popular", "Média", "Luxo", "Mansão"};
    private java.util.List<Casa> imoveisCache = null; // null = ainda não carregou
    private boolean imoveisLoading = false;
    private boolean imoveisErro = false;
    private String filtroFaixa = "TODAS";

    private static class Casa {
        String id = "?";
        String nome = "";
        long preco = 0;
        String bairro = "";
        String zona = "";
        String interior = "";
        String posicao = "";
        String faixa = ""; // POPULAR/MEDIA/LUXO/MANSAO ou "" (só em TODAS)
        boolean agencia = false; // venda de jogador via agência (selo 🤝)
    }

    private View buildImoveis() {
        imoveisCol = new LinearLayout(this);
        View v = scrollCol(imoveisCol);
        renderImoveis();
        return v;
    }

    /** Atualiza toda vez que a aba abre (mantém a lista anterior na tela). */
    private void refreshImoveis() {
        if (imoveisLoading) { renderImoveis(); return; }
        imoveisLoading = true;
        renderImoveis();
        new Thread(() -> {
            java.util.List<Casa> doApp = extrairCasas(httpGet(APP_URL));
            java.util.List<Casa> resultado = null;
            boolean erro = false;
            if (doApp != null && !doApp.isEmpty()) {
                resultado = doApp;
            } else {
                java.util.List<Casa> doFallback = extrairCasas(httpGet(IMOVEIS_URL));
                if (doFallback != null && !doFallback.isEmpty()) resultado = doFallback;
                else if (doApp != null || doFallback != null) resultado = new java.util.ArrayList<>();
                else erro = true; // nenhuma rota respondeu com catálogo
            }
            final java.util.List<Casa> fim = resultado;
            final boolean erroFim = erro;
            runOnUiThread(() -> {
                imoveisLoading = false;
                if (isFinishing() || isDestroyed()) return;
                if (fim != null) { imoveisCache = fim; imoveisErro = false; }
                else imoveisErro = erroFim;
                renderImoveis();
            });
        }).start();
    }

    private void renderImoveis() {
        if (imoveisCol == null) return;
        imoveisCol.removeAllViews();
        imoveisCol.addView(text("🏠 IMÓVEIS", 24, GREEN, true, Gravity.CENTER));
        TextView sub = text("Casas à venda no Nordeste RolePlay", 13, FAINT, false, Gravity.CENTER);
        sub.setPadding(0, dp(4), 0, dp(16));
        imoveisCol.addView(sub);
        imoveisCol.addView(infoCard("🏖️ Como visitar e comprar",
                "Aqui no app é só a vitrine. Para visitar e comprar, entre no jogo "
                + "e vá à imobiliária da praia de Los Santos: digite /gps Imobiliaria. "
                + "A compra é feita dentro do jogo, com o dinheiro do seu personagem "
                + "— não é pelo app.\n\n🤝 Tem casa e quer vender? Fale com o "
                + "atendente da imobiliária (praia de LS, aperte F) para anunciar "
                + "a sua casa pela agência — comissão de 5% só quando vender. "
                + "Casa com 🤝 é venda de jogador via agência."));
        // Filtro por faixa.
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        String[] valores = {"TODAS", "POPULAR", "MEDIA", "LUXO", "MANSAO"};
        String[] rotulos = {"TODAS", "POPULAR", "MÉDIA", "LUXO", "MANSÃO"};
        for (int i = 0; i < valores.length; i++) {
            final String valor = valores[i];
            boolean sel = valor.equals(filtroFaixa);
            Button chip = new Button(this);
            chip.setText(rotulos[i]);
            chip.setTextSize(9);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setAllCaps(false);
            chip.setMaxLines(1);
            chip.setEllipsize(null);
            chip.setMinWidth(0);
            chip.setMinimumWidth(0);
            chip.setPadding(0, 0, 0, 0);
            chip.setTextColor(sel ? Color.parseColor("#1A0D00") : MUTED);
            chip.setBackground(rounded(sel ? GREEN_DARK : CARD, dp(12)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
            lp.setMargins(dp(2), dp(2), dp(2), dp(10));
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> { filtroFaixa = valor; renderImoveis(); });
            chips.addView(chip);
        }
        imoveisCol.addView(chips);

        if (imoveisLoading && imoveisCache == null) {
            imoveisCol.addView(infoCard("Carregando casas...",
                    "Consultando o catálogo da imobiliária. Um instante."));
        } else if (imoveisCache == null || (imoveisErro && imoveisCache.isEmpty())) {
            imoveisCol.addView(infoCard("⚠️ Não consegui carregar as casas",
                    "Pode ser a conexão ou o catálogo ainda sendo atualizado no "
                    + "servidor. Toque em ATUALIZAR CASAS para tentar de novo — "
                    + "ou entre no jogo e veja direto na imobiliária (/gps Imobiliaria)."));
        } else {
            if (imoveisLoading) {
                TextView st = text("Atualizando a lista...", 12, FAINT, false, Gravity.CENTER);
                st.setPadding(0, 0, 0, dp(10));
                imoveisCol.addView(st);
            } else if (imoveisErro) {
                TextView st = text("⚠️ Não consegui atualizar agora — mostrando a última lista.",
                        12, YELLOW, false, Gravity.CENTER);
                st.setPadding(0, 0, 0, dp(10));
                imoveisCol.addView(st);
            }
            java.util.List<Casa> visiveis = new java.util.ArrayList<>();
            for (Casa c : imoveisCache)
                if ("TODAS".equals(filtroFaixa) || filtroFaixa.equals(c.faixa)) visiveis.add(c);
            if (imoveisCache.isEmpty()) {
                imoveisCol.addView(infoCard("Nenhuma casa à venda agora",
                        "O catálogo está vazio no momento. Novas casas aparecem aqui "
                        + "assim que a imobiliária liberar — ou confira no jogo com "
                        + "/gps Imobiliaria."));
            } else if (visiveis.isEmpty()) {
                imoveisCol.addView(infoCard("Nenhuma casa nesta faixa",
                        "Não há casa " + rotuloFaixa(filtroFaixa).toLowerCase()
                        + " à venda agora. Toque em TODAS para ver o catálogo inteiro."));
            } else {
                for (int f = 0; f < FAIXAS.length; f++) {
                    java.util.List<Casa> daFaixa = new java.util.ArrayList<>();
                    for (Casa c : visiveis) if (FAIXAS[f].equals(c.faixa)) daFaixa.add(c);
                    if (daFaixa.isEmpty()) continue;
                    imoveisCol.addView(sectionTitle(emojiFaixa(FAIXAS[f]) + " "
                            + FAIXAS_ROTULO[f].toUpperCase() + " (" + daFaixa.size() + ")"));
                    for (Casa c : daFaixa) imoveisCol.addView(casaCard(c));
                }
                java.util.List<Casa> semFaixa = new java.util.ArrayList<>();
                for (Casa c : visiveis) if (c.faixa.isEmpty()) semFaixa.add(c);
                if (!semFaixa.isEmpty()) {
                    imoveisCol.addView(sectionTitle("🏠 OUTRAS (" + semFaixa.size() + ")"));
                    for (Casa c : semFaixa) imoveisCol.addView(casaCard(c));
                }
            }
        }
        Button atualizar = button("🔄 ATUALIZAR CASAS", CARD, GREEN, 14);
        atualizar.setOnClickListener(v -> refreshImoveis());
        imoveisCol.addView(atualizar);
        Button jogar = button("▶  JOGAR AGORA", GREEN_DARK, Color.parseColor("#1A0D00"), 18);
        jogar.setOnClickListener(v -> play());
        imoveisCol.addView(jogar);
    }

    private LinearLayout casaCard(Casa c) {
        String titulo = "🏠 Casa #" + c.id
                + (c.faixa.isEmpty() ? "" : "  •  " + rotuloFaixa(c.faixa));
        StringBuilder corpo = new StringBuilder();
        if (!c.nome.isEmpty()) corpo.append(c.nome).append("\n");
        if (c.agencia) corpo.append("🤝 Venda de jogador via agência\n");
        corpo.append(c.preco > 0
                ? "💰 R$ " + String.format(new java.util.Locale("pt", "BR"), "%,d", c.preco)
                        + " (dinheiro do jogo)"
                : "💰 Preço na imobiliária, dentro do jogo");
        String local = c.bairro;
        if (!c.zona.isEmpty()) local = local.isEmpty() ? c.zona : local + " • " + c.zona;
        if (!local.isEmpty()) corpo.append("\n📍 ").append(local);
        if (!c.interior.isEmpty()) corpo.append("\n🛋️ Interior: ").append(c.interior);
        if (!c.posicao.isEmpty()) corpo.append("\n🧭 ").append(c.posicao);
        return infoCard(titulo, corpo.toString());
    }

    private String rotuloFaixa(String faixa) {
        for (int i = 0; i < FAIXAS.length; i++)
            if (FAIXAS[i].equals(faixa)) return FAIXAS_ROTULO[i];
        return "Outra";
    }

    private String emojiFaixa(String faixa) {
        if ("POPULAR".equals(faixa)) return "🏡";
        if ("MEDIA".equals(faixa)) return "🏠";
        if ("LUXO".equals(faixa)) return "🏘️";
        if ("MANSAO".equals(faixa)) return "🏰";
        return "🏠";
    }

    /** null = rota sem catálogo/erro; lista (talvez vazia) = catálogo lido. */
    private java.util.List<Casa> extrairCasas(String body) {
        if (body == null) return null;
        try {
            Object raiz = body.trim().startsWith("[")
                    ? new JSONArray(body) : new JSONObject(body);
            java.util.List<Casa> out = new java.util.ArrayList<>();
            if (!coletarCasas(raiz, "", out, true)) return null;
            java.util.Collections.sort(out, (a, b) -> {
                int fa = ordemFaixa(a.faixa), fb = ordemFaixa(b.faixa);
                if (fa != fb) return fa - fb;
                long pa = a.preco > 0 ? a.preco : Long.MAX_VALUE;
                long pb = b.preco > 0 ? b.preco : Long.MAX_VALUE;
                if (pa != pb) return pa < pb ? -1 : 1;
                return a.id.compareTo(b.id);
            });
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private int ordemFaixa(String faixa) {
        for (int i = 0; i < FAIXAS.length; i++)
            if (FAIXAS[i].equals(faixa)) return i;
        return FAIXAS.length;
    }

    /**
     * Coleta casas de array direto, objeto com campo conhecido, objeto
     * agrupado por faixa ({popular:[...], luxo:[...]}) ou item-grupo
     * ({faixa:"Luxo", casas:[...]}). Retorna true se achou um catálogo
     * (mesmo vazio) — é o que separa "sem casas" de "rota sem catálogo".
     */
    private boolean coletarCasas(Object no, String faixaGrupo,
                                 java.util.List<Casa> out, boolean raiz) {
        if (no instanceof JSONArray) {
            JSONArray arr = (JSONArray) no;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item == null) continue;
                Object sub = primeiroPresente(item, "casas", "imoveis", "items", "lista");
                if (sub instanceof JSONArray && campoTexto(item, "preco", "valor").isEmpty()
                        && campoTexto(item, "id", "id_item", "casa_id").isEmpty()) {
                    String f = faixaDeTexto(campoTexto(item, "faixa", "categoria", "classe"));
                    coletarCasas(sub, f.isEmpty() ? faixaGrupo : f, out, false);
                } else {
                    Casa c = casaDeJson(item, faixaGrupo);
                    if (c != null) out.add(c);
                }
            }
            return true;
        }
        if (no instanceof JSONObject) {
            JSONObject obj = (JSONObject) no;
            boolean achou = false;
            // Agrupado por faixa: {popular:[...], media:[...], ...}
            java.util.Iterator<String> chaves = obj.keys();
            while (chaves.hasNext()) {
                String chave = chaves.next();
                String f = faixaDeTexto(chave);
                if (!f.isEmpty() && obj.opt(chave) instanceof JSONArray) {
                    coletarCasas(obj.opt(chave), f, out, false);
                    achou = true;
                }
            }
            if (achou) return true;
            Object lista = primeiroPresente(obj, "imoveis", "casas", "casas_a_venda",
                    "imoveis_a_venda", "catalogo_imoveis", "catalogo");
            if (lista != null) return coletarCasas(lista, faixaGrupo, out, false);
            Object generica = primeiroPresente(obj, "lista", "items", "itens");
            if (generica instanceof JSONArray && pareceCatalogo((JSONArray) generica))
                return coletarCasas(generica, faixaGrupo, out, false);
            Object aninhado = primeiroPresente(obj, "data", "resultado", "result");
            if (aninhado instanceof JSONObject)
                return coletarCasas(aninhado, faixaGrupo, out, false);
            if (aninhado instanceof JSONArray && pareceCatalogo((JSONArray) aninhado))
                return coletarCasas(aninhado, faixaGrupo, out, false);
            // Objeto solto que é uma casa só.
            if (!raiz || pareceCasa(obj)) {
                Casa c = casaDeJson(obj, faixaGrupo);
                if (c != null) { out.add(c); return true; }
            }
        }
        return false;
    }

    private boolean pareceCatalogo(JSONArray arr) {
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item != null && pareceCasa(item)) return true;
        }
        return arr.length() == 0;
    }

    private boolean pareceCasa(JSONObject o) {
        return !campoTexto(o, "preco", "valor", "preco_venda", "valor_venda").isEmpty()
                || !campoTexto(o, "bairro", "zona").isEmpty()
                || (o.has("detalhes") && !campoTexto(o, "id_item").isEmpty());
    }

    private Object primeiroPresente(JSONObject o, String... chaves) {
        for (String k : chaves)
            if (o.has(k) && !o.isNull(k)) return o.opt(k);
        return null;
    }

    /** Campo como texto, olhando também o objeto "detalhes" aninhado. */
    private String campoTexto(JSONObject o, String... chaves) {
        for (String k : chaves) {
            Object v = o.opt(k);
            String t = valorTexto(v);
            if (!t.isEmpty()) return t;
        }
        JSONObject det = o.optJSONObject("detalhes");
        if (det != null) {
            for (String k : chaves) {
                String t = valorTexto(det.opt(k));
                if (!t.isEmpty()) return t;
            }
        }
        return "";
    }

    private String valorTexto(Object v) {
        if (v == null || v == JSONObject.NULL) return "";
        if (v instanceof JSONObject) {
            JSONObject o = (JSONObject) v;
            String t = firstString(o, "nome", "rotulo", "titulo", "texto", "descricao");
            if (!t.isEmpty()) return t;
            String id = firstString(o, "id", "interior_id", "numero");
            return id.isEmpty() ? "" : "#" + id;
        }
        String t = String.valueOf(v).trim();
        return "null".equals(t) ? "" : t;
    }

    private Casa casaDeJson(JSONObject o, String faixaGrupo) {
        // Fora da vitrine quem a API marcar vendido/indisponível.
        String avenda = campoTexto(o, "a_venda", "avenda", "disponivel", "venda")
                .toLowerCase();
        if (avenda.equals("0") || avenda.equals("false") || avenda.equals("nao")
                || avenda.equals("não")) return null;
        String status = semAcentoLower(campoTexto(o, "status", "situacao"));
        if (status.contains("vendid") || status.contains("ocupad")
                || status.contains("indisponivel")) return null;
        Casa c = new Casa();
        String id = campoTexto(o, "id", "id_item", "casa_id", "imovel_id", "numero", "codigo");
        c.id = id.isEmpty() ? "?" : id;
        c.preco = parsePreco(campoTexto(o, "preco", "valor", "preco_venda",
                "valor_venda", "custo", "preco_formatado"));
        c.bairro = campoTexto(o, "bairro", "nome_bairro", "regiao", "localidade", "local");
        c.zona = campoTexto(o, "zona", "cidade", "area");
        if (c.bairro.isEmpty()) { c.bairro = c.zona; c.zona = ""; }
        if (c.bairro.equalsIgnoreCase(c.zona)) c.zona = "";
        c.interior = campoTexto(o, "interior_nome", "nome_interior", "interior",
                "tipo_interior", "interior_tipo");
        if (c.interior.isEmpty()) {
            String iid = campoTexto(o, "interior_id");
            if (!iid.isEmpty()) c.interior = "#" + iid;
        } else if (c.interior.matches("\\d+")) {
            c.interior = "#" + c.interior;
        }
        c.posicao = posicaoTexto(o);
        String nome = campoTexto(o, "nome", "titulo");
        if (nome.isEmpty()) nome = campoTexto(o, "texto", "descricao");
        // "Casa 12" genérico do reporte não vira nome duplicado no card.
        if (!semAcentoLower(nome).matches("casa\\s*#?\\s*" + c.id)) c.nome = nome;
        String agencia = campoTexto(o, "agencia", "via_agencia",
                "venda_jogador").trim().toLowerCase();
        c.agencia = agencia.equals("1") || agencia.equals("true")
                || agencia.equals("sim");
        c.faixa = faixaDeTexto(campoTexto(o, "faixa", "categoria", "classe",
                "padrao", "tipo_imovel"));
        if (c.faixa.isEmpty()) c.faixa = faixaGrupo;
        if (c.faixa.isEmpty() && c.preco > 0) c.faixa = faixaPorPreco(c.preco);
        return c;
    }

    /** Posição/endereço: texto pronto, objeto {x,y} ou campos x/y soltos. */
    private String posicaoTexto(JSONObject o) {
        Object bruto = primeiroPresente(o, "posicao", "pos", "coordenadas",
                "coords", "localizacao", "endereco");
        String endereco = campoTexto(o, "endereco");
        if (bruto instanceof JSONObject) {
            JSONObject p = (JSONObject) bruto;
            double x = p.optDouble("x", Double.NaN);
            double y = p.optDouble("y", Double.NaN);
            if (!Double.isNaN(x) && !Double.isNaN(y))
                return "Posição no mapa: " + Math.round(x) + ", " + Math.round(y)
                        + (endereco.isEmpty() ? "" : " • " + endereco);
            String t = valorTexto(bruto);
            return t.isEmpty() ? endereco : t;
        }
        String t = valorTexto(bruto);
        if (!t.isEmpty()) return t;
        double x = o.optDouble("x", Double.NaN);
        double y = o.optDouble("y", Double.NaN);
        if (!Double.isNaN(x) && !Double.isNaN(y))
            return "Posição no mapa: " + Math.round(x) + ", " + Math.round(y);
        return "";
    }

    private long parsePreco(String bruto) {
        if (bruto == null) return 0;
        String digitos = bruto.replaceAll("[^0-9]", "");
        if (digitos.isEmpty()) return 0;
        try { return Long.parseLong(digitos); } catch (Exception e) { return 0; }
    }

    private String faixaDeTexto(String texto) {
        String t = semAcentoLower(texto);
        if (t.contains("mansao")) return "MANSAO";
        if (t.contains("luxo")) return "LUXO";
        if (t.contains("media") || t.contains("medio")) return "MEDIA";
        if (t.contains("popular")) return "POPULAR";
        return "";
    }

    /** Só quando a API não mandar a faixa: estimativa pelo preço. */
    private String faixaPorPreco(long preco) {
        if (preco < 150000) return "POPULAR";
        if (preco < 400000) return "MEDIA";
        if (preco < 1000000) return "LUXO";
        return "MANSAO";
    }

    // ------------------------------------------------------------- bugs
    // Aba BUGS (v2.4.0): mesma fila do /bugs no jogo e do Discord.
    // POST /api/bugs {nick,tipo,descricao}; GET /api/bugs?nick= status.
    private static final String BUGS_URL = "https://nordeste-roleplay.vercel.app/api/bugs";
    private static final String[] BUG_TIPOS = {
            "mapa", "veiculo", "sistema", "organizacao", "loja", "outro"};
    private static final String[] BUG_TIPOS_NOME = {
            "🗺️ Mapa/objeto", "🚗 Veículo", "⚙️ Sistema",
            "🏴 Organização", "💎 Loja/VIP", "🐞 Outro"};
    private int bugTipoSel = 5;
    private Button[] bugTipoButtons;
    private android.widget.EditText bugNickInput;
    private android.widget.EditText bugDescInput;
    private TextView bugStatusText;
    private LinearLayout bugMeusCol;
    private boolean bugEnviando = false;
    private TextView appVincStatus;
    private Button appVincBotao;
    private Button appVincConfirmar;
    private boolean appVinculado = false;

    private View buildBugs() {
        LinearLayout col = new LinearLayout(this);
        View v = scrollCol(col);
        col.addView(text("🐞 RELATAR BUG", 24, GREEN, true, Gravity.CENTER));
        TextView sub = text("Achou um bug? Conta pra gente! Cai na mesma fila do /bugs no jogo e do Discord.",
                13, FAINT, false, Gravity.CENTER);
        sub.setPadding(0, dp(4), 0, dp(16));
        col.addView(sub);

        LinearLayout vinc = card();
        vinc.addView(text("📱 Vincular conta", 16, TEXT, true, Gravity.START));
        appVincStatus = text("Vincule o app à sua conta: o nick fica salvo e confirmado, sem digitar errado.",
                13, MUTED, false, Gravity.START);
        appVincStatus.setPadding(0, dp(4), 0, dp(10));
        vinc.addView(appVincStatus);
        appVincBotao = button("GERAR CÓDIGO DE VÍNCULO", CARD, GREEN, 14);
        appVincBotao.setOnClickListener(view -> appVinculoAcao());
        vinc.addView(appVincBotao);
        appVincConfirmar = button("JÁ CONFIRMEI NO JOGO", CARD, GREEN, 14);
        appVincConfirmar.setVisibility(View.GONE);
        appVincConfirmar.setOnClickListener(view -> consultarAppVinculo(true));
        vinc.addView(appVincConfirmar);
        col.addView(vinc);

        LinearLayout form = card();
        form.addView(text("Seu nick exato no jogo", 14, TEXT, true, Gravity.START));
        bugNickInput = new android.widget.EditText(this);
        bugNickInput.setHint("Ex.: Leo_Sena");
        bugNickInput.setTextColor(TEXT);
        bugNickInput.setHintTextColor(FAINT);
        bugNickInput.setSingleLine(true);
        bugNickInput.setBackground(rounded(Color.parseColor("#0A0705"), dp(12)));
        bugNickInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        String nickSalvo = getSharedPreferences("nordeste", MODE_PRIVATE)
                .getString("bug_nick", "");
        if (!nickSalvo.isEmpty()) bugNickInput.setText(nickSalvo);
        LinearLayout.LayoutParams nickLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        nickLp.setMargins(0, dp(8), 0, dp(14));
        bugNickInput.setLayoutParams(nickLp);
        form.addView(bugNickInput);

        form.addView(text("Tipo do bug", 14, TEXT, true, Gravity.START));
        bugTipoButtons = new Button[BUG_TIPOS.length];
        for (int linha = 0; linha < 3; linha++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2; c++) {
                final int idx = linha * 2 + c;
                Button b = new Button(this);
                b.setText(BUG_TIPOS_NOME[idx]);
                b.setTextSize(13);
                b.setTypeface(Typeface.DEFAULT_BOLD);
                b.setAllCaps(false);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(50), 1f);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                b.setLayoutParams(lp);
                b.setOnClickListener(view -> {
                    bugTipoSel = idx;
                    pintarBugTipos();
                });
                bugTipoButtons[idx] = b;
                row.addView(b);
            }
            form.addView(row);
        }
        pintarBugTipos();

        TextView descLabel = text("Descreva: o que aconteceu, onde foi e como repetir",
                14, TEXT, true, Gravity.START);
        descLabel.setPadding(0, dp(14), 0, dp(8));
        form.addView(descLabel);
        bugDescInput = new android.widget.EditText(this);
        bugDescInput.setHint("Ex.: a parede da concessionária está invisível e dá pra atravessar");
        bugDescInput.setTextColor(TEXT);
        bugDescInput.setHintTextColor(FAINT);
        bugDescInput.setMinLines(4);
        bugDescInput.setGravity(Gravity.TOP | Gravity.START);
        bugDescInput.setBackground(rounded(Color.parseColor("#0A0705"), dp(12)));
        bugDescInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        form.addView(bugDescInput);

        Button enviar = button("🐞 ENVIAR RELATO", GREEN_DARK,
                Color.parseColor("#1A0D00"), 17);
        enviar.setBackground(gradienteLaranja());
        enviar.setOnClickListener(view -> enviarBug());
        form.addView(enviar);
        bugStatusText = text("", 13, MUTED, false, Gravity.CENTER);
        bugStatusText.setPadding(0, dp(8), 0, 0);
        form.addView(bugStatusText);
        col.addView(form);

        col.addView(sectionTitle("📋 MEUS RELATOS"));
        bugMeusCol = new LinearLayout(this);
        bugMeusCol.setOrientation(LinearLayout.VERTICAL);
        col.addView(bugMeusCol);
        Button atualizar = button("ATUALIZAR MEUS RELATOS", CARD, GREEN, 14);
        atualizar.setOnClickListener(view -> refreshMeusBugs());
        col.addView(atualizar);
        col.addView(infoCard("Também dá pra relatar por aqui:",
                "🎮 No jogo: /bugs (menu na tela, posição vai junto)\n"
                + "💬 Discord: canal 🐞┇bugs ou comando /bug"));
        consultarAppVinculo(false);
        return v;
    }

    private void pintarBugTipos() {
        if (bugTipoButtons == null) return;
        for (int i = 0; i < bugTipoButtons.length; i++) {
            boolean sel = i == bugTipoSel;
            bugTipoButtons[i].setBackground(rounded(sel ? GREEN_DARK : CARD, dp(12)));
            bugTipoButtons[i].setTextColor(sel ? Color.parseColor("#1A0D00") : MUTED);
        }
    }

    private void enviarBug() {
        if (bugEnviando) return;
        String nick = bugNickInput.getText().toString().trim();
        String descricao = bugDescInput.getText().toString().trim();
        if (!nick.matches("[A-Za-z0-9_]{3,24}")) {
            bugStatusText.setText("⚠️ Confere o nick: igualzinho ao do jogo (letras, números e _).");
            return;
        }
        if (descricao.length() < 10) {
            bugStatusText.setText("⚠️ Descreve um pouco mais (mínimo 10 caracteres): o que aconteceu e onde.");
            return;
        }
        bugEnviando = true;
        bugStatusText.setText("Enviando relato...");
        getSharedPreferences("nordeste", MODE_PRIVATE).edit()
                .putString("bug_nick", nick).apply();
        new Thread(() -> {
            String resposta = null;
            int codigo = 0;
            try {
                JSONObject corpo = new JSONObject();
                corpo.put("nick", nick);
                corpo.put("tipo", BUG_TIPOS[bugTipoSel]);
                corpo.put("descricao", descricao);
                corpo.put("device_id", appDeviceId());
                HttpURLConnection conn = (HttpURLConnection) new URL(BUGS_URL).openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("User-Agent", "NordesteRolePlay/2.4.4 (Android)");
                try (java.io.OutputStream out = conn.getOutputStream()) {
                    out.write(corpo.toString().getBytes(StandardCharsets.UTF_8));
                }
                codigo = conn.getResponseCode();
                InputStream in = codigo >= 200 && codigo < 300
                        ? conn.getInputStream() : conn.getErrorStream();
                if (in != null) {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(in, StandardCharsets.UTF_8))) {
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) sb.append(line);
                        resposta = sb.toString();
                    }
                }
                conn.disconnect();
            } catch (Exception ignored) {
            }
            final String resp = resposta;
            final int cod = codigo;
            runOnUiThread(() -> {
                bugEnviando = false;
                if (isFinishing() || isDestroyed()) return;
                try {
                    JSONObject json = resp != null ? new JSONObject(resp) : null;
                    if (cod == 200 && json != null && json.optBoolean("ok")) {
                        int id = json.optJSONObject("relato") != null
                                ? json.optJSONObject("relato").optInt("id", 0) : 0;
                        bugStatusText.setText("✅ Relato #" + id + " registrado! "
                                + "A staff analisa e o status aparece aqui embaixo e no Discord.");
                        bugDescInput.setText("");
                        refreshMeusBugs();
                        return;
                    }
                    String erro = json != null ? json.optString("erro", "") : "";
                    if ("nick_nao_encontrado".equals(erro)) {
                        bugStatusText.setText("⚠️ Nick não encontrado no jogo. "
                                + "Confere se é igualzinho ao da sua conta (já entrou no servidor?).");
                    } else if ("relato_recente".equals(erro)) {
                        bugStatusText.setText("⏳ Você acabou de relatar um bug. Aguarda 1 minuto pro próximo.");
                    } else if ("dados_invalidos".equals(erro)) {
                        bugStatusText.setText("⚠️ Relato inválido: confere nick, tipo e descrição.");
                    } else {
                        bugStatusText.setText("⚠️ Não consegui enviar agora. Confere a internet e tenta de novo.");
                    }
                } catch (Exception e) {
                    bugStatusText.setText("⚠️ Não consegui enviar agora. Confere a internet e tenta de novo.");
                }
            });
        }).start();
    }


    // ------------------------------------------------- vinculo app /app
    // App gera codigo -> player digita /app CODIGO no jogo -> JA CONFIRMEI.
    private String appDeviceId() {
        SharedPreferences prefs = getSharedPreferences("nordeste", MODE_PRIVATE);
        String id = prefs.getString("app_device_id", "");
        if (id.isEmpty()) {
            id = java.util.UUID.randomUUID().toString();
            prefs.edit().putString("app_device_id", id).apply();
        }
        return id;
    }

    private void appVinculoAcao() {
        if (appVinculado) {
            postAppVinculo("desvincular", null, json -> {
                appVinculado = false;
                if (bugNickInput != null) bugNickInput.setEnabled(true);
                appVincStatus.setText("Conta desvinculada deste aparelho.");
                appVincBotao.setText("GERAR CÓDIGO DE VÍNCULO");
                appVincConfirmar.setVisibility(View.GONE);
            });
            return;
        }
        String nick = bugNickInput != null ? bugNickInput.getText().toString().trim() : "";
        if (!nick.matches("[A-Za-z0-9_]{3,24}")) {
            appVincStatus.setText("⚠️ Primeiro preenche seu nick exato no campo abaixo.");
            return;
        }
        appVincStatus.setText("Gerando código...");
        postAppVinculo("inicio", nick, json -> {
            if (json != null && json.optBoolean("ja_vinculado")) {
                consultarAppVinculo(false);
                return;
            }
            String codigo = json != null ? json.optString("codigo", "") : "";
            if (!codigo.isEmpty()) {
                appVincStatus.setText("Seu código: " + codigo
                        + "\nEntre no jogo e digite:  /app " + codigo
                        + "\nVale 10 minutos. Depois volte aqui e toque em JÁ CONFIRMEI.");
                appVincConfirmar.setVisibility(View.VISIBLE);
            } else {
                String erro = json != null ? json.optString("erro", "") : "";
                if ("nick_nao_encontrado".equals(erro)) {
                    appVincStatus.setText("⚠️ Nick não encontrado. Confere se é igual ao da conta (já entrou no servidor?).");
                } else if ("nick_ja_vinculado".equals(erro)) {
                    appVincStatus.setText("⚠️ Essa conta já está vinculada a outro aparelho. Desvincule lá primeiro ou avise a staff.");
                } else {
                    appVincStatus.setText("⚠️ Não consegui gerar o código agora. Confere a internet e tenta de novo.");
                }
            }
        });
    }

    private void consultarAppVinculo(boolean avisarSeNao) {
        postAppVinculo("status", null, json -> {
            if (json != null && json.optBoolean("vinculado")) {
                appVinculado = true;
                String nick = json.optString("nick", "");
                JSONObject j = json.optJSONObject("jogador");
                String extra = "";
                if (j != null) {
                    extra = " • Nível " + j.optInt("nivel", 0)
                            + (j.optBoolean("online") ? " • online agora" : " • offline");
                }
                appVincStatus.setText("✅ Conta vinculada: " + nick + extra);
                appVincBotao.setText("DESVINCULAR ESTE APARELHO");
                appVincConfirmar.setVisibility(View.GONE);
                if (bugNickInput != null && !nick.isEmpty()) {
                    bugNickInput.setText(nick);
                    bugNickInput.setEnabled(false);
                    getSharedPreferences("nordeste", MODE_PRIVATE).edit()
                            .putString("bug_nick", nick).apply();
                }
                refreshMeusBugs();
            } else if (avisarSeNao) {
                appVincStatus.setText("⏳ Ainda não confirmou. Entra no jogo, digita /app CODIGO e toca de novo aqui.");
            }
        });
    }

    private interface AppVincCallback { void aplicar(JSONObject json); }

    private void postAppVinculo(String acao, String nick, AppVincCallback cb) {
        new Thread(() -> {
            JSONObject json = null;
            try {
                JSONObject corpo = new JSONObject();
                corpo.put("acao", acao);
                corpo.put("device_id", appDeviceId());
                if (nick != null) corpo.put("nick", nick);
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        "https://nordeste-roleplay.vercel.app/api/app-vinculo").openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("User-Agent", "NordesteRolePlay/2.4.4 (Android)");
                try (java.io.OutputStream out = conn.getOutputStream()) {
                    out.write(corpo.toString().getBytes(StandardCharsets.UTF_8));
                }
                int codigo = conn.getResponseCode();
                InputStream in = codigo >= 200 && codigo < 300
                        ? conn.getInputStream() : conn.getErrorStream();
                if (in != null) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(in, StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) sb.append(line);
                    }
                    json = new JSONObject(sb.toString());
                }
                conn.disconnect();
            } catch (Exception ignored) {
            }
            final JSONObject resultado = json;
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) cb.aplicar(resultado);
            });
        }).start();
    }

    private void refreshMeusBugs() {
        if (bugMeusCol == null || bugNickInput == null) return;
        String nick = bugNickInput.getText().toString().trim();
        bugMeusCol.removeAllViews();
        if (!nick.matches("[A-Za-z0-9_]{3,24}")) {
            bugMeusCol.addView(infoCard("Seus relatos aparecem aqui",
                    "Preenche seu nick acima e toca em ATUALIZAR MEUS RELATOS."));
            return;
        }
        bugMeusCol.addView(infoCard("Carregando...", "Consultando seus relatos."));
        new Thread(() -> {
            String body = httpGet(BUGS_URL + "?nick=" + nick);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                bugMeusCol.removeAllViews();
                JSONArray relatos = null;
                try {
                    if (body != null) relatos = new JSONObject(body).optJSONArray("relatos");
                } catch (Exception ignored) {
                }
                if (relatos == null || relatos.length() == 0) {
                    bugMeusCol.addView(infoCard("Nenhum relato ainda",
                            "Relatou pelo jogo (/bugs), Discord ou aqui? "
                            + "O status aparece nesta lista."));
                    return;
                }
                for (int i = 0; i < relatos.length(); i++) {
                    JSONObject r = relatos.optJSONObject(i);
                    if (r == null) continue;
                    String status = r.optString("status", "novo");
                    String rotulo = "novo".equals(status) ? "🆕 Novo"
                            : "analisando".equals(status) ? "🔎 Analisando"
                            : "aguardando_acao".equals(status) ? "⏳ Correção pronta"
                            : "resolvido".equals(status) ? "✅ Resolvido"
                            : "rejeitado".equals(status) ? "❌ Não é bug"
                            : "duplicado".equals(status) ? "♻️ Duplicado" : status;
                    String origem = "jogo".equals(r.optString("origem")) ? "🎮 jogo"
                            : "app".equals(r.optString("origem")) ? "📱 app" : "💬 Discord";
                    String corpo = rotulo + " • " + origem + "\n" + r.optString("descricao", "");
                    String resolucao = r.optString("resolucao", "");
                    if (!resolucao.isEmpty()) corpo += "\nResolução: " + resolucao;
                    bugMeusCol.addView(infoCard(
                            "🐞 Relato #" + r.optInt("id", 0), corpo));
                }
            });
        }).start();
    }

    // --------------------------------------------------------------- webview

    /** Aba com WebView (loja/painel): carrega só na primeira abertura. */
    private class WebTab {
        final FrameLayout root;
        final WebView webView;
        private final ProgressBar progress;
        private final LinearLayout errorBox;
        private final String url;
        private boolean loaded = false;

        WebTab(String url) {
            this.url = url;
            root = new FrameLayout(MainActivity.this);
            root.setBackgroundColor(BG);

            webView = new WebView(MainActivity.this);
            WebSettings s = webView.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setLoadWithOverviewMode(true);
            s.setUseWideViewPort(true);
            s.setBuiltInZoomControls(true);
            s.setDisplayZoomControls(false);
            CookieManager.getInstance().setAcceptCookie(true);
            CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

            progress = new ProgressBar(MainActivity.this, null,
                    android.R.attr.progressBarStyleHorizontal);
            progress.setMax(100);
            progress.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, dp(4), Gravity.TOP));

            errorBox = new LinearLayout(MainActivity.this);
            errorBox.setOrientation(LinearLayout.VERTICAL);
            errorBox.setGravity(Gravity.CENTER);
            errorBox.setPadding(dp(28), dp(28), dp(28), dp(28));
            errorBox.setBackgroundColor(BG);
            errorBox.setVisibility(View.GONE);
            errorBox.addView(text("Sem conexão com a página", 18, TEXT, true, Gravity.CENTER));
            TextView hint = text("Confira sua internet e tente de novo.\n" + url,
                    14, MUTED, false, Gravity.CENTER);
            hint.setPadding(0, dp(10), 0, dp(16));
            errorBox.addView(hint);
            Button retry = button("TENTAR DE NOVO", GREEN_DARK,
                    Color.parseColor("#1A0D00"), 16);
            retry.setOnClickListener(v -> {
                errorBox.setVisibility(View.GONE);
                webView.loadUrl(url);
            });
            errorBox.addView(retry);

            webView.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    progress.setProgress(newProgress);
                    progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
                }
            });
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    Uri uri = request.getUrl();
                    String scheme = uri.getScheme();
                    if ("http".equals(scheme) || "https".equals(scheme)) return false;
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (Exception ignored) {
                    }
                    return true;
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest request,
                                            WebResourceError error) {
                    if (request.isForMainFrame()) errorBox.setVisibility(View.VISIBLE);
                }

                @Override
                public void onPageStarted(WebView view, String pageUrl, android.graphics.Bitmap favicon) {
                    esconderLinkAdmin(view);
                }

                @Override
                public void onPageFinished(WebView view, String pageUrl) {
                    progress.setVisibility(View.GONE);
                    esconderLinkAdmin(view);
                }
            });

            root.addView(webView);
            root.addView(progress);
            root.addView(errorBox);
        }

        /** O topo da loja/painel web nunca mostra atalho para a área restrita. */
        private void esconderLinkAdmin(WebView view) {
            view.evaluateJavascript(
                    "(function(){var l=document.querySelectorAll('a[href=\"/admin\"]');"
                            + "for(var i=0;i<l.length;i++){l[i].style.display='none';}})()",
                    null);
        }

        void ensureLoaded() {
            if (!loaded) {
                loaded = true;
                webView.loadUrl(url);
            }
        }

        void destroy() {
            webView.stopLoading();
            webView.destroy();
        }
    }

    // --------------------------------------------------------------- helpers

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    private GradientDrawable gradienteLaranja() {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#FFA000"), Color.parseColor("#E65100")});
        d.setCornerRadius(dp(16));
        return d;
    }

    /** Botao em grade: icone grande, titulo e subtitulo, borda laranja. */
    private LinearLayout tile(String icone, String titulo, String subtitulo,
                              View.OnClickListener clique) {
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER);
        GradientDrawable fundo = rounded(CARD, dp(18));
        fundo.setStroke(dp(1), BORDA);
        t.setBackground(fundo);
        t.setPadding(dp(10), dp(16), dp(10), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(118), 1f);
        lp.setMargins(dp(5), dp(5), dp(5), dp(5));
        t.setLayoutParams(lp);
        t.setClickable(true);
        t.setFocusable(true);
        t.setOnClickListener(clique);
        t.addView(text(icone, 26, AMARELO, true, Gravity.CENTER));
        TextView tit = text(titulo, 15, TEXT, true, Gravity.CENTER);
        tit.setPadding(0, dp(6), 0, dp(2));
        t.addView(tit);
        t.addView(text(subtitulo, 11, FAINT, false, Gravity.CENTER));
        return t;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable fundoCard = rounded(CARD, dp(18));
        fundoCard.setStroke(dp(1), BORDA);
        c.setBackground(fundoCard);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(14));
        c.setLayoutParams(lp);
        return c;
    }

    private TextView sectionTitle(String s) {
        TextView t = text(s, 15, GREEN, true, Gravity.START);
        t.setPadding(dp(2), dp(18), 0, dp(10));
        return t;
    }

    private TextView text(String s, int size, int color, boolean bold, int gravity) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(gravity);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button button(String s, int bg, int fg, int size) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(size);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setTextColor(fg);
        b.setBackground(rounded(bg, dp(14)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        lp.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(lp);
        return b;
    }
}
