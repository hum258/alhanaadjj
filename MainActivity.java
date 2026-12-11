package com.mypocket.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "mypocket_data";
    private static final String KEY_ITEMS = "transactions";
    private static final String KEY_BUDGET = "monthly_budget";
    private static final String KEY_CURRENCY = "currency";
    private final int NAVY = Color.rgb(16,20,38);
    private final int PURPLE = Color.rgb(124,92,252);
    private final int BG = Color.rgb(244,245,250);
    private final int TEXT = Color.rgb(35,39,57);
    private final int MUTED = Color.rgb(130,136,156);
    private LinearLayout root, listBox;
    private TextView balanceText, incomeText, expenseText, budgetText, monthText;
    private JSONArray transactions = new JSONArray();
    private double monthlyBudget = 0;
    private String currency = "ل.س";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY);
        loadData();
        buildScreen();
        refresh();
    }

    private void loadData() {
        android.content.SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        try { transactions = new JSONArray(p.getString(KEY_ITEMS, "[]")); }
        catch (Exception e) { transactions = new JSONArray(); }
        monthlyBudget = Double.longBitsToDouble(p.getLong(KEY_BUDGET, Double.doubleToLongBits(0)));
        currency = p.getString(KEY_CURRENCY, "ل.س");
    }

    private void saveData() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
            .putString(KEY_ITEMS, transactions.toString())
            .putLong(KEY_BUDGET, Double.doubleToLongBits(monthlyBudget))
            .putString(KEY_CURRENCY, currency).apply();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.RIGHT);
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        return t;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = vertical();
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(16), dp(18), dp(28));
        scroll.addView(root);
        setContentView(scroll);

        LinearLayout header = horizontal();
        TextView brand = text("مصروفي", 25, Color.WHITE, true);
        brand.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(48), 1));
        Button settings = smallButton("الإعدادات");
        settings.setOnClickListener(v -> showSettings());
        header.addView(settings);
        LinearLayout headerWrap = vertical();
        headerWrap.setPadding(dp(18), dp(12), dp(18), dp(14));
        headerWrap.setBackground(shape(NAVY, dp(20)));
        headerWrap.addView(header);
        TextView sub = text("تابع دخلك ومصروفاتك بسهولة", 13, 0xFFB8BED3, false);
        sub.setPadding(0, dp(2), 0, 0);
        headerWrap.addView(sub);
        root.addView(headerWrap, lp(-1, -2));

        TextView balanceLabel = text("الرصيد الحالي", 14, MUTED, false);
        balanceLabel.setPadding(0, dp(22), 0, dp(6));
        root.addView(balanceLabel);
        LinearLayout balanceCard = vertical();
        balanceCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        balanceCard.setBackground(shape(Color.WHITE, dp(18)));
        balanceText = text("0 " + currency, 30, TEXT, true);
        balanceText.setGravity(Gravity.RIGHT);
        balanceCard.addView(balanceText);
        TextView note = text("إجمالي الدخل ناقص إجمالي المصروفات", 12, MUTED, false);
        note.setPadding(0, dp(5), 0, 0);
        balanceCard.addView(note);
        root.addView(balanceCard, lp(-1, -2));

        LinearLayout totals = horizontal();
        totals.setPadding(0, dp(12), 0, dp(8));
        LinearLayout inc = totalCard("إجمالي الدخل", true);
        LinearLayout exp = totalCard("إجمالي المصروفات", false);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, dp(94), 1);
        half.setMargins(0,0,dp(7),0); totals.addView(inc, half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, dp(94), 1);
        half2.setMargins(dp(7),0,0,0); totals.addView(exp, half2);
        root.addView(totals);
        monthText = text("ملخص الشهر الحالي", 17, TEXT, true);
        monthText.setPadding(0, dp(12), 0, dp(8));
        root.addView(monthText);

        LinearLayout budgetCard = vertical();
        budgetCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        budgetCard.setBackground(shape(Color.WHITE, dp(16)));
        LinearLayout budgetHead = horizontal();
        TextView budgetTitle = text("الميزانية الشهرية", 14, TEXT, true);
        budgetHead.addView(budgetTitle, new LinearLayout.LayoutParams(0, -2, 1));
        Button editBudget = smallButton("تحديد");
        editBudget.setOnClickListener(v -> showBudgetDialog());
        budgetHead.addView(editBudget);
        budgetCard.addView(budgetHead);
        budgetText = text("لم تحدد ميزانية بعد", 13, MUTED, false);
        budgetText.setPadding(0, dp(9), 0, 0);
        budgetCard.addView(budgetText);
        root.addView(budgetCard);

        LinearLayout actions = horizontal();
        actions.setPadding(0, dp(18), 0, dp(14));
        Button addExpense = actionButton("+ إضافة مصروف", PURPLE);
        addExpense.setOnClickListener(v -> showTransactionDialog(false));
        Button addIncome = actionButton("+ إضافة دخل", 0xFF168A70);
        addIncome.setOnClickListener(v -> showTransactionDialog(true));
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, dp(50), 1);
        a.setMargins(0,0,dp(6),0); actions.addView(addExpense,a);
        LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(0, dp(50), 1);
        b.setMargins(dp(6),0,0,0); actions.addView(addIncome,b);
        root.addView(actions);

        LinearLayout titleRow = horizontal();
        TextView latest = text("آخر العمليات", 18, TEXT, true);
        titleRow.addView(latest, new LinearLayout.LayoutParams(0, -2, 1));
        TextView hint = text("اضغط مطولاً للحذف", 11, MUTED, false);
        titleRow.addView(hint);
        root.addView(titleRow);
        listBox = vertical();
        listBox.setPadding(0, dp(10), 0, 0);
        root.addView(listBox);
        TextView footer = text("بياناتك محفوظة على هذا الجهاز فقط", 11, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(22), 0, 0);
        root.addView(footer);
    }

    private LinearLayout totalCard(String title, boolean income) {
        LinearLayout card = vertical();
        card.setPadding(dp(14), dp(13), dp(14), dp(13));
        card.setBackground(shape(Color.WHITE, dp(16)));
        card.addView(text(title, 12, MUTED, false));
        TextView value = text("0 " + currency, 18, income ? 0xFF168A70 : 0xFFE45C69, true);
        value.setPadding(0, dp(7), 0, 0);
        if (income) incomeText = value; else expenseText = value;
        card.addView(value);
        return card;
    }

    private Button smallButton(String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(11); b.setTextColor(PURPLE);
        b.setAllCaps(false); b.setPadding(dp(8),0,dp(8),0);
        b.setBackground(shape(0xFFF0EDFF, dp(10)));
        return b;
    }

    private Button actionButton(String label, int color) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(14); b.setTextColor(Color.WHITE);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setAllCaps(false);
        b.setBackground(shape(color, dp(13)));
        return b;
    }

    private void showTransactionDialog(boolean isIncome) {
        LinearLayout form = vertical();
        form.setPadding(dp(8), dp(8), dp(8), 0);
        EditText amount = new EditText(this);
        amount.setHint("المبلغ");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(amount);
        EditText title = new EditText(this);
        title.setHint(isIncome ? "مصدر الدخل (مثلاً راتب)" : "وصف المصروف (مثلاً طعام)");
        form.addView(title);
        String[] cats = isIncome
            ? new String[]{"راتب", "عمل إضافي", "هدية", "أخرى"}
            : new String[]{"طعام", "مواصلات", "تسوق", "فواتير", "صحة", "ترفيه", "تعليم", "أخرى"};
        Spinner category = new Spinner(this);
        category.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cats));
        form.addView(category);
        new AlertDialog.Builder(this)
            .setTitle(isIncome ? "إضافة دخل جديد" : "إضافة مصروف جديد")
            .setView(form)
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("حفظ", (dialog, which) -> {
                String raw = amount.getText().toString().trim().replace(',', '.');
                try {
                    double value = Double.parseDouble(raw);
                    if (value <= 0) throw new Exception();
                    JSONObject item = new JSONObject();
                    item.put("id", System.currentTimeMillis());
                    item.put("amount", value);
                    item.put("title", title.getText().toString().trim().isEmpty() ? cats[category.getSelectedItemPosition()] : title.getText().toString().trim());
                    item.put("category", cats[category.getSelectedItemPosition()]);
                    item.put("income", isIncome);
                    item.put("date", System.currentTimeMillis());
                    transactions.put(item);
                    saveData(); refresh();
                    Toast.makeText(this, "تم حفظ العملية", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(this, "أدخل مبلغاً صحيحاً أكبر من صفر", Toast.LENGTH_LONG).show();
                }
            }).show();
    }

    private void showBudgetDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("قيمة الميزانية الشهرية");
        if (monthlyBudget > 0) input.setText(String.valueOf(monthlyBudget));
        new AlertDialog.Builder(this).setTitle("الميزانية الشهرية")
            .setMessage("حدد الحد الذي تريد عدم تجاوزه للمصروفات.")
            .setView(input).setNegativeButton("إلغاء", null)
            .setPositiveButton("حفظ", (d,w) -> {
                try {
                    monthlyBudget = Double.parseDouble(input.getText().toString().trim().replace(',', '.'));
                    if (monthlyBudget < 0) monthlyBudget = 0;
                    saveData(); refresh();
                } catch (Exception e) {
                    Toast.makeText(this, "أدخل رقماً صحيحاً", Toast.LENGTH_SHORT).show();
                }
            }).show();
    }

    private void showSettings() {
        String[] currencies = {"ل.س", "ر.س", "$", "€", "د.أ", "د.إ"};
        int selected = 0;
        for (int i=0;i<currencies.length;i++) if (currencies[i].equals(currency)) selected=i;
        new AlertDialog.Builder(this).setTitle("إعدادات التطبيق")
            .setSingleChoiceItems(currencies, selected, (d, which) -> {
                currency = currencies[which]; saveData(); refresh(); d.dismiss();
            })
            .setNegativeButton("إغلاق", null).show();
    }

    private void refresh() {
        double income = 0, expense = 0, monthExpense = 0;
        long now = System.currentTimeMillis();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(now);
        int currentMonth = cal.get(java.util.Calendar.MONTH);
        int currentYear = cal.get(java.util.Calendar.YEAR);
        for (int i=0;i<transactions.length();i++) {
            JSONObject o = transactions.optJSONObject(i);
            if (o == null) continue;
            double amount = o.optDouble("amount",0);
            if (o.optBoolean("income")) income += amount;
            else {
                expense += amount;
                java.util.Calendar c = java.util.Calendar.getInstance();
                c.setTimeInMillis(o.optLong("date",0));
                if (c.get(java.util.Calendar.MONTH)==currentMonth && c.get(java.util.Calendar.YEAR)==currentYear) monthExpense += amount;
            }
        }
        balanceText.setText(money(income-expense));
        incomeText.setText(money(income));
        expenseText.setText(money(expense));
        if (monthlyBudget > 0) {
            int percent = (int)Math.min(100, (monthExpense/monthlyBudget)*100);
            budgetText.setText("استخدمت " + money(monthExpense) + " من " + money(monthlyBudget) + " (" + percent + "%)");
        } else budgetText.setText("لم تحدد ميزانية بعد");
        listBox.removeAllViews();
        if (transactions.length()==0) {
            TextView empty = text("لا توجد عمليات حتى الآن. أضف أول مصروف أو دخل!", 13, MUTED, false);
            empty.setGravity(Gravity.CENTER); empty.setPadding(dp(8), dp(25), dp(8), dp(25));
            listBox.addView(empty);
            return;
        }
        for (int i=transactions.length()-1; i>=0; i--) {
            final int index = i;
            JSONObject o = transactions.optJSONObject(i);
            if (o == null) continue;
            boolean inc = o.optBoolean("income");
            LinearLayout row = horizontal();
            row.setPadding(dp(13), dp(12), dp(13), dp(12));
            row.setBackground(shape(Color.WHITE, dp(13)));
            LinearLayout.LayoutParams rowLp = lp(-1,-2);
            rowLp.setMargins(0,0,0,dp(8));
            LinearLayout info = vertical();
            info.addView(text(o.optString("title","عملية"), 14, TEXT, true));
            String date = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(new Date(o.optLong("date")));
            TextView detail = text(o.optString("category","") + " • " + date, 11, MUTED, false);
            detail.setPadding(0,dp(4),0,0); info.addView(detail);
            row.addView(info, new LinearLayout.LayoutParams(0,-2,1));
            TextView amount = text((inc ? "+ " : "− ") + money(o.optDouble("amount")), 14, inc ? 0xFF168A70 : 0xFFE45C69, true);
            amount.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
            row.addView(amount);
            row.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setTitle("حذف العملية؟")
                    .setMessage("هل تريد حذف هذه العملية نهائياً؟")
                    .setNegativeButton("إلغاء",null)
                    .setPositiveButton("حذف",(d,w) -> {
                        JSONArray updated = new JSONArray();
                        for(int j=0;j<transactions.length();j++) if(j!=index) updated.put(transactions.opt(j));
                        transactions=updated; saveData(); refresh();
                    }).show();
                return true;
            });
            listBox.addView(row,rowLp);
        }
    }

    private String money(double n) {
        return new DecimalFormat("#,##0.##").format(n) + " " + currency;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
