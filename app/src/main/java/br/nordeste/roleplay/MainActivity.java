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
 * Nordeste RolePlay v2.3.1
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
    private static final int TAB_EVENTOS = 4;
    private static final int TAB_PAINEL = 5;

    private int currentTab = TAB_HOME;
    private View homeView;
    private LinearLayout rankingCol;
    private LinearLayout eventosCol;
    private LinearLayout orgsCol;
    private View rankingView;
    private View eventosView;
    private View orgsView;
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
        eventosView = buildEventos();
        lojaTab = new WebTab(LOJA_URL);
        painelTab = new WebTab(PAINEL_URL);
        content.addView(homeView);
        content.addView(rankingView);
        content.addView(orgsView);
        content.addView(eventosView);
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
        bar.setPadding(dp(8), dp(8), dp(8), dp(8));

        String[] labels = {"⌂ INÍCIO", "★ LOJA", "🏆 RANK", "🏴 ORGS", "🎉 EVENTOS", "⚙ PAINEL"};
        tabButtons = new Button[6];
        for (int i = 0; i < 6; i++) {
            final int tab = i;
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setTextSize(10);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setAllCaps(false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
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
        eventosView.setVisibility(tab == TAB_EVENTOS ? View.VISIBLE : View.GONE);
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

        TextView footer = text("Desenvolvido por LeoSena  •  v2.3.1", 12, FAINT, false, Gravity.CENTER);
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
            conn.setRequestProperty("User-Agent", "NordesteRolePlay/2.3.1 (Android)");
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
            String body=httpGet("https://nordeste-roleplay.vercel.app/api/app");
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
