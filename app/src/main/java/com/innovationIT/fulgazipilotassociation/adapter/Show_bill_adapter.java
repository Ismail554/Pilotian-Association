package com.innovationIT.fulgazipilotassociation.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.TransactionActivity;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.showbill.Data;
import com.innovationIT.fulgazipilotassociation.showbill.Datum;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import org.json.JSONObject;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Show_bill_adapter extends RecyclerView.Adapter<Show_bill_adapter.Bill_ShowViewHolder> {
    Context context;
    List<Datum> billData;
    SessionManager sessionManager;
    public Show_bill_adapter(Context context, List<Datum> billData) {
        this.context = context;
        this.billData = billData;
    }
    @NonNull
    @Override
    public Show_bill_adapter.Bill_ShowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_paid_bills, parent, false);
        return new Bill_ShowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Show_bill_adapter.Bill_ShowViewHolder holder, int position) {
        Datum data = billData.get(position);

        holder.id_name_tv.setText(String.valueOf(data.getName()));
        holder.amount_tv.setText("Amount: "+data.getAmount());
        holder.lastDate_tv.setText(String.valueOf("Last Date: "+data.getLastDate()));
        holder.month_tv.setText(String.valueOf("Month: "+data.getMonth()));
        holder.year_tv.setText(String.valueOf("Year: "+data.getYear()));
        holder.phone_tv.setText(String.valueOf("Phone: "+data.getPhone()));
        holder.payDate_tv.setText(String.valueOf("Payment at:  "+data.getPaymentDate()));


        // Load image using Glide
//        if (data.getImage() != null) {
//            Glide.with(context)
//                    .load(data.getImage())
//                    .placeholder(R.drawable.ic_profile)
//                    .error(R.drawable.ic_profile)
//                    .into(holder.member_IV);
//        }
//        else {
//            holder.member_IV.setImageResource(R.drawable.ic_profile);
//        }
        holder.itemView.setOnClickListener(v -> showBillDialog(data));

        holder.billPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                printBill(data.getId());
            }
        });

    }

    private void printBill(Integer id) {
        sessionManager = new SessionManager(context);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.bill_print("Bearer "+savedToken,id).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    try {
                        String jsonResponse = response.body().string();
                        JSONObject jsonObject = new JSONObject(jsonResponse);
                        String htmlContent = jsonObject.getString("html");
                        htmlContent = htmlContent.replace("\\r\\n", "")
                                .replace("\\n", "")
                                .replace("\\r", "")
                                .replace("\\", "");
                        convertHtmlToPdf(htmlContent);
                    } catch (Exception e) {
                        Toast.makeText(context, "Failed to process response", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "Failed to download", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(context, "Server Error!", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void convertHtmlToPdf(String htmlContent) {
        // Create hidden WebView
        WebView webView = new WebView(context);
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
        PrintManager printManager = (PrintManager) context.getSystemService(Context.PRINT_SERVICE);

        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter("Transaction Report");
        PrintAttributes.Builder builder = new PrintAttributes.Builder();
        builder.setMediaSize(PrintAttributes.MediaSize.ISO_A4);
        builder.setResolution(new PrintAttributes.Resolution("pdf", Context.PRINT_SERVICE, 600, 600));
        builder.setMinMargins(PrintAttributes.Margins.NO_MARGINS);

        PrintJob printJob = printManager.print("Transaction Report", printAdapter, builder.build());

        Toast.makeText(context, "Opening Report...", Toast.LENGTH_SHORT).show();
    }

    private void showBillDialog(Datum data) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.item_allbills, null);
        builder.setView(dialogView);

        TextView name = dialogView.findViewById(R.id.id_name_tv);
        TextView phone = dialogView.findViewById(R.id.phone_tv);
        TextView lastDate = dialogView.findViewById(R.id.lastDate_tv);
        TextView month = dialogView.findViewById(R.id.month_tv);
        TextView year = dialogView.findViewById(R.id.year_tv);
        TextView amount = dialogView.findViewById(R.id.amount_tv);
        TextView remark = dialogView.findViewById(R.id.remark_tv);
        TextView createdAt = dialogView.findViewById(R.id.createdAtTV);

        name.setText("Name: " + data.getName());
        phone.setText("Phone: " + data.getPhone());
        amount.setText("Amount: " + data.getAmount());
        month.setText("Month: " + data.getMonth());
        year.setText("Year: " + data.getYear());
        lastDate.setText("Last Date: " + data.getLastDate());
        remark.setText("" + data.getMark());
        createdAt.setText("Created " + data.getCreatedAt());

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();


    }


    @Override
    public int getItemCount() {
        return billData.size();
    }

    public class Bill_ShowViewHolder extends RecyclerView.ViewHolder {
        TextView id_name_tv, amount_tv, lastDate_tv, month_tv, year_tv, phone_tv, payDate_tv;
        ImageView member_IV, billPrint;
        public Bill_ShowViewHolder(@NonNull View itemView) {
            super(itemView);
            id_name_tv = itemView.findViewById(R.id.id_name_tv);
            amount_tv = itemView.findViewById(R.id.amount_tv);
            lastDate_tv = itemView.findViewById(R.id.lastDate_tv);
            month_tv = itemView.findViewById(R.id.month_tv);
            year_tv = itemView.findViewById(R.id.year_tv);
            member_IV = itemView.findViewById(R.id.memberImage);
            phone_tv = itemView.findViewById(R.id.phone_tv);
            payDate_tv = itemView.findViewById(R.id.payDate_tv);
            billPrint = itemView.findViewById(R.id.billPrint);
        }
    }
}
