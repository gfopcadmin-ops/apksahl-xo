package com.apksahl.xo;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** إكس أو — APKSahl. ثلاثة في صف واحد: ضد الجهاز بثلاثة مستويات (سهل، متوسط، صعب بلا انهزام) أو لاعبان على نفس الجهاز. */
public class MainActivity extends Activity {
    private Ui u;
    private final int c1 = 0xFF5B2A86, c2 = 0xFF9B5DE5;
    private final int xColor = 0xFF0B6E4F, oColor = 0xFFC98B1E;
    private final TextView[] cells = new TextView[9];
    private int[] b = new int[9];
    private final int[][] LINES = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}};
    private int level = 2; // 0 سهل 1 متوسط 2 صعب 3 لاعبان
    private boolean over = false, aiTurn = false;
    private int turn = 1, xw = 0, ow = 0, dr = 0;
    private TextView status, sx, so, sd;
    private TextView[] chips = new TextView[4];
    private final String[] LV = {"سهل", "متوسط", "صعب", "لاعبان"};
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Random rnd = new Random();

    @Override
    protected void onCreate(Bundle bb) {
        super.onCreate(bb);
        u = new Ui(this);
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("ألعاب APK سهل", "إكس أو", "ثلاثة في صف واحد — تحدَّ الجهاز بذكاء متدرّج أو العب مع صديق على نفس الجهاز.", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        card.addView(u.tv("مستوى الخصم", 13.5f, u.muted, false));
        LinearLayout lr = u.row();
        lr.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            chips[i] = u.chip(LV[i], i == level, c1);
            chips[i].setTextSize(13);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 3) lp.setMarginEnd(u.dp(6));
            lr.addView(chips[i], lp);
            chips[i].setOnClickListener(new View.OnClickListener() { public void onClick(View v) { level = idx; syncChips(); reset(); } });
        }
        card.addView(lr, u.match(8));

        status = u.tv("دورك — أنت ✕", 17, u.ink, true);
        status.setGravity(Gravity.CENTER);
        card.addView(status, u.match(16));

        // لوحة اللعب 3×3
        LinearLayout board = u.col();
        board.setBackground(u.rd(0xFFEDE4F7, 24));
        board.setPadding(u.dp(10), u.dp(10), u.dp(10), u.dp(10));
        board.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        board.setLayoutParams(u.match(16));
        for (int r = 0; r < 3; r++) {
            LinearLayout rr = u.row();
            rr.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
            rr.setGravity(Gravity.CENTER);
            for (int c = 0; c < 3; c++) {
                final int idx = r * 3 + c;
                cells[idx] = new TextView(this);
                cells[idx].setGravity(Gravity.CENTER);
                cells[idx].setTextSize(44);
                cells[idx].setTypeface(Ui.heavy());
                cells[idx].setBackground(u.rdStroke(Color.WHITE, 18, 0xFFE2D5F2, 2f));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, u.dp(96), 1f);
                lp.setMargins(u.dp(5), u.dp(5), u.dp(5), u.dp(5));
                rr.addView(cells[idx], lp);
                cells[idx].setOnClickListener(new View.OnClickListener() { public void onClick(View v) { onCell(idx); } });
            }
            board.addView(rr);
        }
        card.addView(board);

        // لوحة النتائج
        LinearLayout sc = u.row();
        sc.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        LinearLayout cX = u.col(); cX.setGravity(Gravity.CENTER);
        TextView lX = u.tv("فوزك ✕", 12.5f, u.muted, true); lX.setGravity(Gravity.CENTER);
        sx = u.tv("0", 22, xColor, true); sx.setGravity(Gravity.CENTER);
        cX.addView(lX); cX.addView(sx, u.match(2));
        LinearLayout cD = u.col(); cD.setGravity(Gravity.CENTER);
        TextView lD = u.tv("تعادل", 12.5f, u.muted, true); lD.setGravity(Gravity.CENTER);
        sd = u.tv("0", 22, u.muted, true); sd.setGravity(Gravity.CENTER);
        cD.addView(lD); cD.addView(sd, u.match(2));
        LinearLayout cO = u.col(); cO.setGravity(Gravity.CENTER);
        TextView lO = u.tv("الخصم ◯", 12.5f, u.muted, true); lO.setGravity(Gravity.CENTER);
        so = u.tv("0", 22, oColor, true); so.setGravity(Gravity.CENTER);
        cO.addView(lO); cO.addView(so, u.match(2));
        sc.addView(cX, u.weight(1f)); sc.addView(cD, u.weight(1f)); sc.addView(cO, u.weight(1f));
        card.addView(sc, u.match(14));

        TextView btn = u.button("لعبة جديدة", c1, c2);
        card.addView(btn);
        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { reset(); } });
        body.addView(card);

        LinearLayout tip = u.panel(0xFFF1EBFA, 18, 14);
        tip.setLayoutParams(u.match(12));
        tip.addView(u.tv("كيف تفوز؟", 14, 0xFF3C1F63, true));
        tip.addView(u.tv("أنت تلعب بالرمز ✕ وتبدأ أولاً. اجمع ثلاث علامات في صف أو عمود أو قطر قبل الجهاز. المستوى «صعب» يستخدم خوارزمية مينيماكس، لذا أفضل نتيجة ممكنة هي التعادل!", 13, u.muted, false), u.match(4));
        body.addView(tip);

        reset();
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private void onCell(int i) {
        if (over) return;
        if (level == 3) {
            if (b[i] != 0) return;
            place(i, turn == 1 ? 1 : 2);
            if (finishIfDone()) return;
            turn = turn == 1 ? 2 : 1;
            status.setText(turn == 1 ? "دور اللاعب ✕" : "دور اللاعب ◯");
            return;
        }
        if (aiTurn || b[i] != 0) return;
        place(i, 1);
        if (finishIfDone()) return;
        aiTurn = true;
        status.setText("الجهاز يفكّر…");
        h.postDelayed(new Runnable() { public void run() {
            if (over) { aiTurn = false; return; }
            int mv = aiMove();
            if (mv >= 0) place(mv, 2);
            aiTurn = false;
            if (finishIfDone()) return;
            turn = 1;
            status.setText("دورك — أنت ✕");
        } }, 320);
    }

    private void syncChips() {
        for (int i = 0; i < 4; i++) {
            boolean on = i == level;
            chips[i].setTextColor(on ? 0xFFFFFFFF : u.ink);
            chips[i].setTypeface(on ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
            chips[i].setBackground(on ? u.rd(c1, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
        }
    }

    private void reset() {
        h.removeCallbacksAndMessages(null);
        for (int i = 0; i < 9; i++) { b[i] = 0; cells[i].setText(""); cells[i].setBackground(u.rdStroke(Color.WHITE, 18, 0xFFE2D5F2, 2f)); cells[i].setEnabled(true); }
        over = false; aiTurn = false; turn = 1;
        status.setText(level == 3 ? "دور اللاعب ✕" : "دورك — أنت ✕");
    }

    private void place(int i, int p) {
        b[i] = p;
        cells[i].setText(p == 1 ? "✕" : "◯");
        cells[i].setTextColor(p == 1 ? xColor : oColor);
    }

    private boolean finishIfDone() {
        int[] w = winner(b);
        if (w != null) {
            over = true;
            for (int i : w) cells[i].setBackground(u.rd(0xFFCDEFD8, 18));
            if (b[w[0]] == 1) { xw++; status.setText("🎉 مبروك! فزت على الجهاز"); }
            else { ow++; status.setText(level == 3 ? "فاز اللاعب ◯" : "فاز الجهاز — حاول مرة أخرى"); }
            updateScores();
            return true;
        }
        boolean full = true;
        for (int v : b) if (v == 0) full = false;
        if (full) { over = true; dr++; status.setText("تعادل — لا غالب ولا مغلوب"); updateScores(); return true; }
        return false;
    }

    private void updateScores() {
        sx.setText("" + xw);
        so.setText("" + ow);
        sd.setText("" + dr);
    }

    private int[] winner(int[] s) {
        for (int[] l : LINES) if (s[l[0]] != 0 && s[l[0]] == s[l[1]] && s[l[1]] == s[l[2]]) return l;
        return null;
    }

    private int aiMove() {
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (b[i] == 0) free.add(i);
        if (free.isEmpty()) return -1;
        if (level == 0) return free.get(rnd.nextInt(free.size()));
        if (level == 1 && rnd.nextDouble() < 0.45) return free.get(rnd.nextInt(free.size()));
        // مينيماكس: الجهاز = 2 يريد التعظيم، اللاعب = 1 التقليل
        int best = Integer.MIN_VALUE, mv = free.get(0);
        for (int i : free) {
            b[i] = 2;
            int sc = minimax(b, 0, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
            b[i] = 0;
            if (sc > best) { best = sc; mv = i; }
        }
        return mv;
    }

    private int minimax(int[] s, int depth, boolean max, int alpha, int beta) {
        int[] w = winner(s);
        if (w != null) return s[w[0]] == 2 ? 10 - depth : depth - 10;
        boolean full = true;
        for (int v : s) if (v == 0) full = false;
        if (full) return 0;
        if (max) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 9; i++) if (s[i] == 0) {
                s[i] = 2;
                best = Math.max(best, minimax(s, depth + 1, false, alpha, beta));
                s[i] = 0;
                alpha = Math.max(alpha, best);
                if (beta <= alpha) break;
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 9; i++) if (s[i] == 0) {
                s[i] = 1;
                best = Math.min(best, minimax(s, depth + 1, true, alpha, beta));
                s[i] = 0;
                beta = Math.min(beta, best);
                if (beta <= alpha) break;
            }
            return best;
        }
    }
}
