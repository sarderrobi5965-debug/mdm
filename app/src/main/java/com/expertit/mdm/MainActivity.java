package com.expertit.mdm;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.security.SecureRandom;

public final class MainActivity extends Activity {
    private static final String PREFERENCES = "demo_enrollment";
    private static final String KEY_ENROLLED = "enrolled";
    private static final String KEY_CUSTOMERS = "customers";
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int INK = Color.rgb(27, 39, 51);
    private static final int MUTED = Color.rgb(90, 105, 120);
    private static final int BLUE = Color.rgb(31, 95, 191);
    private static final int SURFACE = Color.rgb(244, 247, 251);

    private TextView enrollmentMessage;
    private Button enrollButton;
    private Button endDemoButton;
    private CheckBox consent;
    private LinearLayout customerList;
    private TextView customerSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24), dp(28), dp(24), dp(32));
        page.setBackgroundColor(Color.WHITE);
        scrollView.addView(page);

        addText(page, "EMI Device Manager", 26, INK, true, dp(4));
        addText(page, "Device management with clear notice and your consent.", 16, MUTED, false, dp(20));

        addPanel(page, "Before you enroll",
                "This is a local demo only. It simulates enrollment on this device; it does not contact a server, send device information, or apply management policies.");

        addText(page, "Administrator access", 19, INK, true, dp(20));
        Button googleAdminButton = new Button(this);
        googleAdminButton.setText("Continue with Google (admin)");
        googleAdminButton.setEnabled(false);
        page.addView(googleAdminButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        addText(page, "Unavailable until Google sign-in and the admin server are configured. Admin access must be verified by the server.",
                14, MUTED, false, dp(4));

        addText(page, "What the service can provide", 19, INK, true, dp(20));
        addFeature(page, "Device inventory", "View enrolled device model and Android version.");
        addFeature(page, "EMI plan status", "Review payment status, due dates, and account support.");
        addFeature(page, "Policies and compliance", "See the management policies assigned to an enrolled device.");
        addFeature(page, "Notifications and support", "Receive account notices and contact support or raise a dispute.");
        addFeature(page, "Admin audit history", "Administrators should be able to review who changed a policy and when.");

        addText(page, "Admin customer desk", 19, INK, true, dp(20));
        customerSummary = addText(page, "", 14, MUTED, false, dp(4));
        addCustomerForm(page);
        addEnrollmentCodeSection(page);
        addText(page, "Registered customers", 17, INK, true, dp(16));
        customerList = new LinearLayout(this);
        customerList.setOrientation(LinearLayout.VERTICAL);
        page.addView(customerList);

        consent = new CheckBox(this);
        consent.setText("I have read the enrollment and privacy information.");
        consent.setTextColor(INK);
        consent.setPadding(0, dp(12), 0, dp(8));
        page.addView(consent);

        enrollButton = new Button(this);
        enrollButton.setText("Start demo enrollment");
        page.addView(enrollButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        endDemoButton = new Button(this);
        endDemoButton.setText("End demo enrollment");
        page.addView(endDemoButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        enrollmentMessage = addText(page, "", 14, MUTED, false, dp(8));
        consent.setOnCheckedChangeListener((button, checked) -> enrollButton.setEnabled(checked));
        enrollButton.setOnClickListener(view -> {
            if (!consent.isChecked()) {
                return;
            }
            getSharedPreferences(PREFERENCES, MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_ENROLLED, true)
                    .apply();
            updateEnrollmentState(true);
        });
        endDemoButton.setOnClickListener(view -> {
            getSharedPreferences(PREFERENCES, MODE_PRIVATE)
                    .edit()
                    .remove(KEY_ENROLLED)
                    .apply();
            updateEnrollmentState(false);
        });
        updateEnrollmentState(getSharedPreferences(PREFERENCES, MODE_PRIVATE)
                .getBoolean(KEY_ENROLLED, false));

        addText(page, "This starter app does not track, lock, or control your device. Production enrollment requires a configured Android Enterprise management service.",
                14, MUTED, false, dp(24));
        setContentView(scrollView);
        refreshCustomerList();
    }

    private void addCustomerForm(LinearLayout parent) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackgroundColor(SURFACE);
        parent.addView(panel, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        addText(panel, "Create customer account", 17, INK, true, 0);
        EditText name = addInput(panel, "Customer full name");
        EditText phone = addInput(panel, "Phone number");
        EditText email = addInput(panel, "Customer email");
        EditText deviceId = addInput(panel, "Device serial / IMEI");
        EditText emiAmount = addInput(panel, "Monthly EMI amount");
        EditText dueAmount = addInput(panel, "Opening due amount");

        Button createButton = new Button(this);
        createButton.setText("Create customer and enrollment code");
        panel.addView(createButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        TextView createResult = addText(panel, "", 14, MUTED, false, dp(6));

        createButton.setOnClickListener(view -> {
            String customerName = name.getText().toString().trim();
            String phoneValue = phone.getText().toString().trim();
            String emailValue = email.getText().toString().trim();
            String deviceValue = deviceId.getText().toString().trim();
            String emiValue = emiAmount.getText().toString().trim();
            String dueValue = dueAmount.getText().toString().trim();

            if (customerName.isEmpty() || phoneValue.isEmpty() || deviceValue.isEmpty()
                    || emiValue.isEmpty() || dueValue.isEmpty()) {
                createResult.setText("Enter the name, phone, device ID, monthly EMI, and opening due.");
                return;
            }

            try {
                Double.parseDouble(emiValue);
                Double.parseDouble(dueValue);
            } catch (NumberFormatException exception) {
                createResult.setText("EMI and due amounts must be numbers.");
                return;
            }

            String code = createCustomer(customerName, phoneValue, emailValue,
                    deviceValue, emiValue, dueValue);
            createResult.setText("Customer created. Enrollment code: " + code);
            name.setText("");
            phone.setText("");
            email.setText("");
            deviceId.setText("");
            emiAmount.setText("");
            dueAmount.setText("");
        });
    }

    private EditText addInput(LinearLayout parent, String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextColor(INK);
        input.setHintTextColor(MUTED);
        input.setSingleLine(true);
        parent.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return input;
    }

    private void addEnrollmentCodeSection(LinearLayout parent) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackgroundColor(SURFACE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(10);
        parent.addView(panel, params);

        addText(panel, "QR / enrollment code", 17, INK, true, 0);
        addText(panel, "This demo uses manual code entry. Camera/QR scanning can be added later.",
                14, MUTED, false, dp(4));
        EditText codeInput = addInput(panel, "Enter enrollment code");
        TextView codeResult = addText(panel, "", 14, MUTED, false, dp(6));
        Button verifyButton = new Button(this);
        verifyButton.setText("Verify customer code");
        panel.addView(verifyButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        verifyButton.setOnClickListener(view -> {
            JSONObject customer = findCustomer(codeInput.getText().toString().trim());
            if (customer == null) {
                codeResult.setText("Code not found.");
                return;
            }
            try {
                codeResult.setText("Matched: " + customer.getString("name")
                        + " | Device " + customer.getString("deviceId")
                        + " | Status " + customer.getString("status"));
            } catch (JSONException exception) {
                codeResult.setText("Code matched, but customer data is invalid.");
            }
        });
    }

    private void updateEnrollmentState(boolean enrolled) {
        consent.setChecked(enrolled);
        consent.setEnabled(!enrolled);
        enrollButton.setEnabled(!enrolled && consent.isChecked());
        enrollButton.setVisibility(enrolled ? View.GONE : View.VISIBLE);
        endDemoButton.setVisibility(enrolled ? View.VISIBLE : View.GONE);
        enrollmentMessage.setText(enrolled
                ? "Demo enrolled on this device only. No data was sent and no device policy was applied."
                : "Not enrolled. Choose the consent checkbox to try the local demo.");
    }

    private JSONArray readCustomers() {
        String saved = getSharedPreferences(PREFERENCES, MODE_PRIVATE)
                .getString(KEY_CUSTOMERS, "[]");
        try {
            return new JSONArray(saved);
        } catch (JSONException exception) {
            return new JSONArray();
        }
    }

    private void saveCustomers(JSONArray customers) {
        getSharedPreferences(PREFERENCES, MODE_PRIVATE)
                .edit()
                .putString(KEY_CUSTOMERS, customers.toString())
                .apply();
        refreshCustomerList();
    }

    private String createCustomer(String name, String phone, String email, String deviceId,
                                  String emiAmount, String dueAmount) {
        JSONArray customers = readCustomers();
        JSONObject customer = new JSONObject();
        String code = generateCustomerCode(customers);
        try {
            customer.put("id", "CUS-" + System.currentTimeMillis());
            customer.put("name", name);
            customer.put("phone", phone);
            customer.put("email", email);
            customer.put("deviceId", deviceId);
            customer.put("emiAmount", emiAmount);
            customer.put("dueAmount", dueAmount);
            customer.put("status", "Active");
            customer.put("code", code);
            customer.put("recharges", new JSONArray());
            customers.put(customer);
        } catch (JSONException exception) {
            return "";
        }
        saveCustomers(customers);
        return code;
    }

    private String generateCustomerCode(JSONArray customers) {
        SecureRandom random = new SecureRandom();
        while (true) {
            StringBuilder code = new StringBuilder("MDM-");
            for (int i = 0; i < 6; i++) {
                code.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            String candidate = code.toString();
            if (findCustomer(candidate, customers) == null) {
                return candidate;
            }
        }
    }

    private JSONObject findCustomer(String code) {
        return findCustomer(code, readCustomers());
    }

    private JSONObject findCustomer(String code, JSONArray customers) {
        for (int i = 0; i < customers.length(); i++) {
            try {
                JSONObject customer = customers.getJSONObject(i);
                if (code.equalsIgnoreCase(customer.optString("code"))) {
                    return customer;
                }
            } catch (JSONException ignored) {
            }
        }
        return null;
    }

    private void refreshCustomerList() {
        if (customerList == null) {
            return;
        }
        customerList.removeAllViews();
        JSONArray customers = readCustomers();
        if (customers.length() == 0) {
            addText(customerList, "No customers registered in this local demo.", 14, MUTED, false, dp(4));
        } else {
            for (int i = 0; i < customers.length(); i++) {
                try {
                    addCustomerCard(customers, i, customers.getJSONObject(i));
                } catch (JSONException ignored) {
                }
            }
        }
        customerSummary.setText(customers.length() + " customer"
                + (customers.length() == 1 ? "" : "s") + " registered locally");
    }

    private void addCustomerCard(JSONArray customers, int index, JSONObject customer) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackgroundColor(SURFACE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        customerList.addView(card, params);

        try {
            addText(card, customer.getString("name"), 16, BLUE, true, 0);
            addText(card, "Status: " + customer.getString("status"), 14, INK, false, dp(4));
            addText(card, "Phone: " + customer.optString("phone"), 14, MUTED, false, dp(2));
            addText(card, "Email: " + customer.optString("email"), 14, MUTED, false, dp(2));
            addText(card, "Device: " + customer.getString("deviceId"), 14, MUTED, false, dp(2));
            addText(card, "EMI: " + customer.getString("emiAmount")
                    + " | Due: " + customer.getString("dueAmount"), 14, MUTED, false, dp(2));
            addText(card, "Code: " + customer.getString("code"), 14, INK, false, dp(2));

            JSONArray recharges = customer.optJSONArray("recharges");
            int rechargeCount = recharges == null ? 0 : recharges.length();
            addText(card, "Recharge records: " + rechargeCount, 14, MUTED, false, dp(2));
        } catch (JSONException exception) {
            addText(card, "Invalid customer record", 14, MUTED, false, 0);
        }

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(actions, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Button recharge = new Button(this);
        recharge.setText("Recharge");
        recharge.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        actions.addView(recharge);

        Button control = new Button(this);
        control.setText("Demo control");
        control.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        actions.addView(control);

        recharge.setOnClickListener(view -> showRechargeDialog(customers, index, customer));
        control.setOnClickListener(view -> showControlDialog(customers, index, customer));
    }

    private void showRechargeDialog(JSONArray customers, int index, JSONObject customer) {
        EditText amount = addStandaloneInput("Recharge amount");
        new AlertDialog.Builder(this)
                .setTitle("Add recharge record")
                .setView(amount)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (dialog, which) -> {
                    try {
                        double value = Double.parseDouble(amount.getText().toString().trim());
                        if (value <= 0) {
                            return;
                        }
                        double due = customer.optDouble("dueAmount", 0);
                        due = Math.max(0, due - value);
                        customer.put("dueAmount", String.format("%.2f", due));
                        JSONArray recharges = customer.optJSONArray("recharges");
                        if (recharges == null) {
                            recharges = new JSONArray();
                            customer.put("recharges", recharges);
                        }
                        JSONObject record = new JSONObject();
                        record.put("amount", String.format("%.2f", value));
                        record.put("createdAt", System.currentTimeMillis());
                        recharges.put(record);
                        customers.put(index, customer);
                        saveCustomers(customers);
                    } catch (NumberFormatException | JSONException ignored) {
                    }
                })
                .show();
    }

    private EditText addStandaloneInput(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextColor(INK);
        input.setHintTextColor(MUTED);
        input.setPadding(dp(20), dp(12), dp(20), dp(12));
        input.setSingleLine(true);
        return input;
    }

    private void showControlDialog(JSONArray customers, int index, JSONObject customer) {
        String[] choices = {"Active", "Suspended", "Released"};
        new AlertDialog.Builder(this)
                .setTitle("Demo account control")
                .setMessage("Changes only the local demo status. No phone, SIM, or device is controlled.")
                .setItems(choices, (dialog, selected) -> {
                    try {
                        customer.put("status", choices[selected]);
                        customers.put(index, customer);
                        saveCustomers(customers);
                    } catch (JSONException ignored) {
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addFeature(LinearLayout parent, String title, String detail) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackgroundColor(SURFACE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        parent.addView(card, params);
        addText(card, title, 16, BLUE, true, 0);
        addText(card, detail, 14, MUTED, false, dp(4));
    }

    private void addPanel(LinearLayout parent, String title, String detail) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackgroundColor(SURFACE);
        parent.addView(panel, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        addText(panel, title, 17, INK, true, 0);
        addText(panel, detail, 14, MUTED, false, dp(6));
    }

    private TextView addText(LinearLayout parent, String text, int sizeSp, int color, boolean bold, int topMargin) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setGravity(Gravity.START);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMargin;
        parent.addView(view, params);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
