package com.mano.zakat;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class Main extends Activity {
    static final int BG = Color.parseColor("#04140E"), CARD = Color.parseColor("#0C2E22"), GD = Color.parseColor("#FCD34D"), TXT = Color.parseColor("#EFFFF6"), SUB = Color.parseColor("#86B9A2"), GRN = Color.parseColor("#4ADE80"), RED = Color.parseColor("#F87171");
    EditText gp, cash, gg, gk, sg, sp_, trade, debt; TextView out; SharedPreferences sp; boolean loading;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String money(double v) { return String.format(Locale.US, "%,.2f", v); }
    double num(EditText e) { try { return Double.parseDouble(e.getText().toString().trim()); } catch (Exception x) { return 0; } }

    EditText field(LinearLayout c, String label, String key, String def) {
        c.addView(tv(label, 13, SUB, true), lp(10)); EditText e = new EditText(this); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setTextColor(TXT); e.setTextSize(16); e.setSingleLine(true); e.setHint("0");
        e.setHintTextColor(SUB); e.setBackground(bg(CARD, 12)); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setGravity(Gravity.START); e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); e.setTag(key);
        String v = sp.getString(key, def); if (!v.isEmpty()) e.setText(v);
        e.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int d) {} public void onTextChanged(CharSequence s, int a, int b, int d) {} public void afterTextChanged(Editable ed) { sp.edit().putString(key, ed.toString()).apply(); calc(); } });
        c.addView(e, lp(4)); return e;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🌙 زكاتي", 30, GD, true)); c.addView(tv("احسب زكاة المال بسهولة. الأسعار تدخلها أنت من سوق اليوم", 14, SUB, false));
        out = tv("", 15, TXT, true); out.setPadding(dp(16), dp(16), dp(16), dp(16)); out.setBackground(bg(Color.parseColor("#0F5132"), 20)); c.addView(out, lp(14));
        c.addView(tv("السعر الحالي", 16, GD, true), lp(18)); gp = field(c, "سعر جرام الذهب عيار ٢٤ (جنيه) — لازم تدخله", "gp", "");
        c.addView(tv("أموالك", 16, GD, true), lp(18));
        cash = field(c, "نقود وحسابات بنكية (جنيه)", "cash", ""); trade = field(c, "بضاعة تجارة وديون مستحقة لك (جنيه)", "trade", "");
        gg = field(c, "ذهب: الوزن بالجرام", "gg", ""); gk = field(c, "ذهب: العيار (٢٤ أو ٢١ أو ١٨)", "gk", "21"); sg = field(c, "فضة: الوزن بالجرام (اختياري)", "sg", ""); sp_ = field(c, "سعر جرام الفضة (جنيه، لو أدخلت فضة)", "spr", "");
        c.addView(tv("عليك", 16, GD, true), lp(18)); debt = field(c, "ديون واجبة السداد الآن (جنيه)", "debt", "");
        c.addView(tv("ملاحظات: النصاب ٨٥ جرام ذهب عيار ٢٤. يشترط مرور سنة هجرية (حولان الحول) على المال. نسبة الزكاة ٢.٥٪. ذهب الاستعمال الشخصي للزينة فيه خلاف بين العلماء، فالحساب هنا يضمّه احتياطاً. هذه أداة حساب تقريبية وليست فتوى، فاسأل أهل العلم في حالتك.", 12, SUB, false), lp(18));
        setContentView(sv); calc();
    }

    void calc() {
        if (out == null || debt == null) return; double g = num(gp);
        if (g <= 0) { out.setText("ادخل سعر جرام الذهب عيار ٢٤ علشان يتحسب النصاب."); return; }
        double gold24 = num(gg) * (num(gk) <= 0 ? 24 : num(gk)) / 24.0, goldVal = gold24 * g, silver = num(sg) * num(sp_);
        double total = num(cash) + num(trade) + goldVal + silver, net = Math.max(0, total - num(debt)), nisab = 85 * g, z = net * 0.025;
        StringBuilder s = new StringBuilder();
        s.append("إجمالي أموالك: ").append(money(total)).append(" ج.م\nبعد الديون: ").append(money(net)).append(" ج.م\nالنصاب (٨٥ جم ذهب): ").append(money(nisab)).append(" ج.م\n\n");
        if (net >= nisab) s.append("✅ بلغت النصاب\nالزكاة الواجبة (٢.٥٪): ").append(money(z)).append(" ج.م"); else s.append("لم تبلغ النصاب، لا زكاة عليك الآن.\nباقي للنصاب: ").append(money(nisab - net)).append(" ج.م");
        out.setText(s.toString()); out.setTextColor(net >= nisab ? Color.WHITE : TXT);
    }
}
