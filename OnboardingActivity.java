package com.vtuber.overlay;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Guia da primeira vez. Passo 1: permissões. Depois, um tutorial curto: Camadas, Engrenagem,
 * Modelos, Collab, Comunidade e a aba de gravação (a Live não tem tutorial).
 */
public class OnboardingActivity extends Activity {
    private static final int STEPS = 7;
    private int step = 0;
    private TextView sOverlay, sCamera, sMic, sNotif;
    private LinearLayout body, dots;
    private TextView back, next;
    private ScrollView sv;

    @Override protected void onCreate(Bundle b) { super.onCreate(b); build(); render(); }
    @Override protected void onResume() { super.onResume(); refresh(); }

    private int dp(int v) { return Ui.dp(this, v); }

    private void build() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Ui.BG);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(14), dp(16), dp(12));

        sv = new ScrollView(this); sv.setVerticalScrollBarEnabled(false);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        sv.addView(body);
        col.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));

        dots = new LinearLayout(this); dots.setOrientation(LinearLayout.HORIZONTAL); dots.setGravity(Gravity.CENTER);
        dots.setPadding(0, dp(8), 0, dp(8));
        col.addView(dots, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout foot = new LinearLayout(this); foot.setOrientation(LinearLayout.HORIZONTAL);
        back = Ui.button(this, "Voltar", false, v -> { if (step > 0) { step--; render(); } else finishGuide(); });
        next = Ui.button(this, "Próximo", true, v -> { if (step < STEPS - 1) { step++; render(); } else finishGuide(); });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, dp(48), 1); bp.rightMargin = dp(5);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, dp(48), 1); np.leftMargin = dp(5);
        foot.addView(back, bp); foot.addView(next, np);
        col.addView(foot, new LinearLayout.LayoutParams(-1, -2));

        int w = Math.min(dp(560), getResources().getDisplayMetrics().widthPixels);
        root.addView(col, new FrameLayout.LayoutParams(w, -1, Gravity.CENTER_HORIZONTAL));
        setContentView(root);
    }

    private void finishGuide() {
        AppSettings.p(this).edit().putBoolean("onboarding_done", true).apply();
        finish();
    }

    @Override public void onBackPressed() {
        if (step > 0) { step--; render(); } else super.onBackPressed();
    }

    // ---------- Páginas ----------
    private void header(int iconRes, String title, String sub) {
        LinearLayout h = new LinearLayout(this); h.setOrientation(LinearLayout.HORIZONTAL); h.setGravity(Gravity.CENTER_VERTICAL);
        if (iconRes != 0) {
            ImageView iv = new ImageView(this); iv.setImageResource(iconRes); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            h.addView(iv, new LinearLayout.LayoutParams(dp(56), dp(56)));
        }
        LinearLayout t = new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL);
        t.addView(Ui.text(this, "PASSO " + (step + 1) + " DE " + STEPS, 11, Ui.YELLOW, true));
        t.addView(Ui.text(this, title, 22, Ui.TEXT, true));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1); tp.leftMargin = iconRes != 0 ? dp(12) : 0;
        h.addView(t, tp);
        body.addView(h, new LinearLayout.LayoutParams(-1, -2));
        if (sub != null) {
            TextView s = Ui.text(this, sub, 13, Ui.MUTED, false); s.setPadding(dp(2), dp(10), 0, dp(6));
            body.addView(s);
        }
    }

    private void bullets(String... items) {
        LinearLayout k = Ui.card(this);
        k.setLayoutParams(Ui.lpm(this, -1, -2, 0, 8, 0, 0));
        for (String it : items) {
            TextView x = Ui.text(this, "•  " + it, 14, Ui.TEXT, false);
            x.setPadding(0, dp(5), 0, dp(5));
            k.addView(x);
        }
        body.addView(k);
    }

    private LinearLayout perm(String title, String why, TextView status, View.OnClickListener allow) {
        status.setTextSize(18); status.setTextColor(Ui.YELLOW); status.setPadding(dp(4), 0, dp(10), 0);
        LinearLayout right = new LinearLayout(this); right.setOrientation(LinearLayout.HORIZONTAL); right.setGravity(Gravity.CENTER_VERTICAL);
        right.addView(status);
        right.addView(Ui.button(this, "Permitir", true, allow));
        return Ui.row(this, title, why, right);
    }

    private void render() {
        body.removeAllViews();
        sOverlay = sCamera = sMic = sNotif = null;
        switch (step) {
            case 0: {
                header(0, "Bem-vindo ao VTuber Lab", "Antes de tudo, permita as quatro coisas abaixo. Toque em Permitir em cada uma; o ✓ mostra o que já está liberado.");
                sOverlay = new TextView(this); sCamera = new TextView(this); sMic = new TextView(this); sNotif = new TextView(this);
                LinearLayout k = Ui.card(this);
                k.addView(perm("Exibir sobre outros apps", "Para o Vtuber, o chat e os atalhos aparecerem por cima de qualquer app.", sOverlay, v ->
                    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())))));
                k.addView(divider());
                k.addView(perm("Câmera", "Para o Vtuber acompanhar o movimento do seu rosto.", sCamera, v -> ask(Manifest.permission.CAMERA)));
                k.addView(divider());
                k.addView(perm("Microfone", "Para o Pngtuber falar, para gravar sua voz, para a live e para o Collab.", sMic, v -> ask(Manifest.permission.RECORD_AUDIO)));
                k.addView(divider());
                k.addView(perm("Notificações", "Para os botões Pausar e Parar da gravação e da live.", sNotif, v -> {
                    if (Build.VERSION.SDK_INT >= 33) ask(Manifest.permission.POST_NOTIFICATIONS);
                }));
                k.setLayoutParams(Ui.lpm(this, -1, -2, 0, 8, 0, 0));
                body.addView(k);
                break;
            }
            case 1:
                header(R.drawable.ui_layers, "Sistema de camadas", "O primeiro botão da esquerda. Ele mostra tudo que está na tela, de cima (mais na frente) para baixo.");
                bullets("Sempre existem o Modelo (seu Vtuber ou Pngtuber) e a Paisagem (o fundo).",
                    "O + cria uma camada nova: Acessório fica na frente do modelo e acompanha ele; Objeto fica atrás e fica parado.",
                    "Toque numa camada para ver as opções: seguir ou fixar, mandar para frente ou para trás, remover.",
                    "Segure e arraste uma camada para mudar a ordem.",
                    "Na tela, arraste um objeto para mover, use dois dedos para mudar o tamanho e dê um toque rápido para remover.");
                break;
            case 2:
                header(R.drawable.ui_gear, "Configurações do modelo", "A engrenagem abre os ajustes do modelo que está em uso.");
                bullets("Calibrar ajusta o modelo a você. Fundo verde liga e desliga o chroma.",
                    "Posição do vídeo escolhe como a gravação é salva: automática, paisagem ou retrato.",
                    "Personagem padrão volta para a Verônica.",
                    "Configurações do app mostra os botões laterais, as transições entre salas, os créditos e este guia.",
                    "Tocar no Vtuber mostra os atalhos do modelo, se ele tiver.");
                break;
            case 3:
                header(R.drawable.ui_swap, "Trocar de modelo", "O botão do meio abre a janela de Modelos.");
                bullets("Use as abas Vtuber e Pngtuber. Toque num modelo para usar.",
                    "Segure um modelo para Editar, Exportar ou Deletar.",
                    "Importar traz um ZIP de Vtuber. O Pngtuber usa só duas imagens: parado e falando.",
                    "Em Pngtuber, Criar novo monta o seu a partir dessas duas imagens.");
                break;
            case 4:
                header(R.drawable.ui_collab, "Collab", "Para fazer live junto com um amigo, cada um com seu modelo.");
                bullets("Criar Sala gera o seu código; mande para o amigo.",
                    "O amigo toca em Entrar Sala e digita o código. A conexão é direta entre os celulares, sem servidor.",
                    "Use Sair ou Encerrar quando terminar.");
                break;
            case 5:
                header(R.drawable.ui_group, "Comunidade", "O último botão da aba de criação.");
                bullets("Aqui ficam Vtubers e Pngtubers enviados por outras pessoas para você baixar e usar.",
                    "Depois de baixar, o modelo aparece na janela de Modelos.");
                break;
            case 6:
                header(R.drawable.ui_rec_settings, "Aba de gravação", "Deslize a tela para o lado para trocar entre a aba de criação e a de gravação.");
                bullets("O botão vermelho começa a gravar. O app vai para o fundo e o Vtuber continua na tela. Toque nele de novo para parar.",
                    "Pausar aparece enquanto grava. Também dá para pausar e parar pela notificação.",
                    "Ajustes da gravação: resolução, FPS, qualidade, formato, microfone, som interno e contagem regressiva. Os atalhos prontos já deixam tudo certo para você.",
                    "Minhas gravações lista os vídeos salvos em Filmes/VTuberLab, para assistir, enviar ou apagar.",
                    "Nos Ajustes da gravação você escolhe gravar o microfone, o som interno do celular (Android 10+) ou os dois.");
                break;
        }
        // pontos de progresso
        dots.removeAllViews();
        for (int i = 0; i < STEPS; i++) {
            View d = new View(this);
            d.setBackground(Ui.rounded(this, i == step ? Ui.YELLOW : Ui.BORDER, 999));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(i == step ? 20 : 8), dp(8)); lp.leftMargin = dp(3); lp.rightMargin = dp(3);
            dots.addView(d, lp);
        }
        back.setText(step == 0 ? "Pular" : "Voltar");
        next.setText(step == STEPS - 1 ? "Começar" : "Próximo");
        sv.scrollTo(0, 0);
        refresh();
    }

    private View divider() {
        View d = new View(this); d.setBackgroundColor(Ui.BORDER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(1)); p.topMargin = dp(4); p.bottomMargin = dp(4);
        d.setLayoutParams(p);
        return d;
    }

    private void ask(String perm) { requestPermissions(new String[]{perm}, 21); }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) { super.onRequestPermissionsResult(code, p, r); refresh(); }

    private boolean has(String perm) { return checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED; }

    private void refresh() {
        if (sOverlay == null) return;
        sOverlay.setText(Settings.canDrawOverlays(this) ? "✓" : "•");
        sCamera.setText(has(Manifest.permission.CAMERA) ? "✓" : "•");
        sMic.setText(has(Manifest.permission.RECORD_AUDIO) ? "✓" : "•");
        sNotif.setText(Build.VERSION.SDK_INT < 33 || has(Manifest.permission.POST_NOTIFICATIONS) ? "✓" : "•");
    }
}
