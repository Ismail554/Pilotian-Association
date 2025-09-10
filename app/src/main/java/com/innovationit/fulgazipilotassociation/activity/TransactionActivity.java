package com.innovationit.fulgazipilotassociation.activity;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;

import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.RetroficClient;
import com.innovationit.fulgazipilotassociation.adapter.TransactionAdapter;
import com.innovationit.fulgazipilotassociation.api.ApiService;
import com.innovationit.fulgazipilotassociation.transaction.Datum;
import com.innovationit.fulgazipilotassociation.transaction.TransactionResponse;
import com.innovationit.fulgazipilotassociation.utils.SessionManager;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransactionActivity extends AppCompatActivity {

    private static RecyclerView recyclerView;
    private static ApiService apiService;
    private static TransactionAdapter invoiceAdapter;
    private static List<Datum> invoiceList = new ArrayList<>();
    private SessionManager sessionManager;
    private TextView reportTV;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_envoices);

        colorChangeStatusBar();
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        reportTV = findViewById(R.id.reportTV);
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.getTransactions("Bearer " +savedToken, "", "").enqueue(new Callback<TransactionResponse>() {
            @Override
            public void onResponse(Call<TransactionResponse> call, Response<TransactionResponse> response) {
                switch (response.code()) {
                    case 200:
                        if (response.body() != null && response.body().getData() != null) {
                            TransactionResponse resp = response.body();
                            invoiceList = resp.getData().getData();
                            // Sort transactions by creation date (newest first)
                            Collections.sort(invoiceList, new Comparator<Datum>() {
                                @Override
                                public int compare(Datum t1, Datum t2) {
                                    // Compare by createdAt field for more accurate sorting
                                    if (t1.getCreatedAt() != null && t2.getCreatedAt() != null) {
                                        return t2.getCreatedAt().compareTo(t1.getCreatedAt());
                                    }
                                    // Fallback to formatted date if createdAt is null
                                    if (t1.getCreatedAtFormatted() != null && t2.getCreatedAtFormatted() != null) {
                                        return t2.getCreatedAtFormatted().compareTo(t1.getCreatedAtFormatted());
                                    }
                                    return 0;
                                }
                            });
                            setRecycler();
                        } else {
                            Toast.makeText(TransactionActivity.this, "No data available.", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    case 204:
                        Toast.makeText(TransactionActivity.this, "No content (no transactions).", Toast.LENGTH_SHORT).show();
                        break;
                    case 403:
                        Toast.makeText(TransactionActivity.this, "Unauthorized access.", Toast.LENGTH_SHORT).show();
                        break;
                    default:
                        Toast.makeText(TransactionActivity.this, "Failed to load the data. Error code: " + response.code(), Toast.LENGTH_SHORT).show();
                        break;
                }
            }

            @Override
            public void onFailure(Call<TransactionResponse> call, Throwable t) {
                Toast.makeText(TransactionActivity.this, "No Transaction available" , Toast.LENGTH_SHORT).show();
            }
        });

        reportTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                printReport();
            }
        });
    }

    private void printReport() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_report_print_layout);
        TextView etFromDate ,etToDate;
        Button btnPrint;
        etFromDate = dialog.findViewById(R.id.etFromDate);
        etToDate = dialog.findViewById(R.id.etToDate);
        btnPrint = dialog.findViewById(R.id.btnPrint);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            WindowManager.LayoutParams layoutParams = window.getAttributes();
            layoutParams.gravity = Gravity.CENTER;
            layoutParams.y = -280; // Exactly from top
            layoutParams.horizontalMargin = 6;
            window.setAttributes(layoutParams);

        }
        dialog.show();

        etFromDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(etFromDate);
            }
        });

        etToDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(etToDate);
            }
        });

        btnPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String from = etFromDate.getText().toString();
                String to = etToDate.getText().toString();

                printReportFromApi(from,to);
            }
        });
    }

    private void printReportFromApi(String from, String to) {
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.report_print("Bearer "+savedToken,from,to).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    try {
                        String jsonResponse = response.body().string();
                        JSONObject jsonObject = new JSONObject(jsonResponse);
                        String htmlContent = jsonObject.getString("html");
                        htmlContent = htmlContent
                                .replace("\\r\\n", "")
                                .replace("\\n", "")
                                .replace("\\r", "")
                                .replace("\\", "");
                        convertHtmlToPdf(htmlContent);
                    } catch (Exception e) {
                        Toast.makeText(TransactionActivity.this, "Failed to process response", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(TransactionActivity.this, "Failed to download", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(TransactionActivity.this, "Server Error!", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void convertHtmlToPdf(String htmlContent) {
        // Create hidden WebView
        WebView webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(false); // no JS needed
        webView.getSettings().setDomStorageEnabled(true);  // important for complex HTML
        webView.setVisibility(View.INVISIBLE); // hide the WebView

        webView.loadDataWithBaseURL("file:///android_asset/", htmlContent, "text/html", "UTF-8", null);

        webView.setWebViewClient(new WebViewClient() {
            public void onPageFinished(WebView view, String url) {
                // Once loaded, create PDF
                createWebPrintJob(view);
            }
        });
    }
    private void createWebPrintJob(WebView webView) {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);

        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter("Transaction Report");
        PrintAttributes.Builder builder = new PrintAttributes.Builder();
        builder.setMediaSize(PrintAttributes.MediaSize.ISO_A4);
        builder.setResolution(new PrintAttributes.Resolution("pdf", Context.PRINT_SERVICE, 600, 600));
        builder.setMinMargins(PrintAttributes.Margins.NO_MARGINS);

        PrintJob printJob = printManager.print("Transaction Report", printAdapter, builder.build());

        Toast.makeText(this, "Opening Report...", Toast.LENGTH_SHORT).show();
    }

    private void showDatePickerDialog(TextView targetTextView) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                targetTextView.getContext(),
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Format date: add 0-padding if needed
                    String formattedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    targetTextView.setText(formattedDate);
                },
                year, month, day
        );

        datePickerDialog.show();
    }


    private void setRecycler() {
        recyclerView = findViewById(R.id.envoice_rv);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        invoiceAdapter = new TransactionAdapter(TransactionActivity.this,invoiceList);
        recyclerView.setAdapter(invoiceAdapter);
    }


    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void addTransaction(View view) {
        startActivity(new Intent(TransactionActivity.this,AddTransactionActivity.class));
    }

    public void colorChangeStatusBar() {
        GradientDrawable gradientDrawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#A4DD00"), Color.parseColor("#A4DD00")}
        );
        gradientDrawable.setCornerRadius(0f);

// Create a View and apply gradient as background
        View statusBarView = new View(this);
        statusBarView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                getStatusBarHeight()
        ));
        statusBarView.setBackground(gradientDrawable);

// Add the View to the root layout
        ViewGroup rootView = findViewById(android.R.id.content);
        rootView.addView(statusBarView);

    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }
}