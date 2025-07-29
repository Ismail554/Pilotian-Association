package com.innovationIT.fulgazipilotassociation.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import org.json.JSONObject;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.accounts.Datum;
import com.innovationIT.fulgazipilotassociation.activity.AccountActivity;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import android.graphics.Color;
import android.widget.LinearLayout;
import android.animation.ValueAnimator;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.classess.OwnershipTransfer;
import android.os.Bundle;

public class AccountsAdapter extends RecyclerView.Adapter<AccountsAdapter.AccountsViewHolder> {
    Context context;
    List<Datum> account;
    private Set<Integer> expandedPositions = new HashSet<>();

    public AccountsAdapter(Context context, List<Datum> account) {
        this.context = context;
        this.account = account;
    }

    @NonNull
    @Override
    public AccountsAdapter.AccountsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_account_card, parent,false);
        return new AccountsViewHolder(view);
    }

    @SuppressLint("ResourceAsColor")
    @Override
    public void onBindViewHolder(@NonNull AccountsAdapter.AccountsViewHolder holder, int position) {
        Datum accounts = account.get(position);
        // Handle account name null case
        Object accountNameObj = accounts.getName();
        boolean isAuthorAccount = (accountNameObj == null || String.valueOf(accountNameObj).equals("null") || String.valueOf(accountNameObj).trim().isEmpty());
        if (isAuthorAccount) {
            holder.accountHolder.setText("Author Account");
            holder.accountHolder.setTextColor(Color.RED);
            if (holder.expandableLayout != null) {
                holder.expandableLayout.setVisibility(View.GONE);
            }
        } else {
            holder.accountHolder.setText(String.valueOf("Name: " +accountNameObj));
            // Animate expandableLayout as before
            boolean isExpanded = expandedPositions.contains(position);
            if (holder.expandableLayout != null) {
                if (isExpanded && holder.expandableLayout.getVisibility() != View.VISIBLE) {
                    expandView(holder.expandableLayout);
                } else if (!isExpanded && holder.expandableLayout.getVisibility() == View.VISIBLE) {
                    collapseView(holder.expandableLayout);
                }
            }
        }
        holder.accountNum_tv.setText("Phone: +88" +String.valueOf(accounts.getPhone()));
        holder.amount_tv.setText("Amount: " + String.valueOf(accounts.getAmount()));
        holder.createdAt_tv.setText("Generated at: "+ String.valueOf(accounts.getCreatedAt()));
//        holder.accountHolder.setText("Name: "+ String.valueOf(accounts.getName()));

        boolean isExpanded = expandedPositions.contains(position);
        // Animate expandableLayout
        if (holder.expandableLayout != null) {
            if (isExpanded && holder.expandableLayout.getVisibility() != View.VISIBLE) {
                expandView(holder.expandableLayout);
            } else if (!isExpanded && holder.expandableLayout.getVisibility() == View.VISIBLE) {
                collapseView(holder.expandableLayout);
            }
        }
        // Remove: holder.transferOwnership_btn.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        // Set expandable_layout visibility
        if (holder.expandableLayout != null) {
            holder.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        }
        holder.transferOwnership_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                OwnershipTransfer dialog = new OwnershipTransfer();
                Bundle args = new Bundle();
                args.putString("account_holder_name", accounts.getName());
                Object memberIdObj = accounts.getMemberId();
                if (memberIdObj != null) {
                    if (memberIdObj instanceof Number) {
                        args.putString("member_id", String.valueOf(((Number) memberIdObj).intValue()));
                    } else {
                        args.putString("member_id", memberIdObj.toString());
                    }
                }
                if (accounts.getId() != null) {
                    args.putString("account_id", String.valueOf(((Number) accounts.getId()).intValue()));
                }
                dialog.setArguments(args);
                // Show as DialogFragment if context is FragmentActivity
                if (context instanceof androidx.fragment.app.FragmentActivity) {
                    // Set the listener to refresh accounts after transfer
                    if (context instanceof com.innovationIT.fulgazipilotassociation.activity.AccountActivity) {
                        dialog.setOnOwnershipTransferredListener(() -> {
                            ((com.innovationIT.fulgazipilotassociation.activity.AccountActivity) context).refreshAccounts();
                        });
                    }
                    dialog.show(((androidx.fragment.app.FragmentActivity) context).getSupportFragmentManager(), "OwnershipTransfer");
                } else {
                    Toast.makeText(context, "Cannot show dialog: context is not FragmentActivity", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Add billPrint click listener for printAccount API
        holder.billPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                printAccount(accounts.getId());
            }
        });

        // Set activeInactive button color and text based on is_active
        if (holder.activeInactive != null && accounts.getIsActive() != null) {
            if (accounts.getIsActive() == 0) {
                holder.activeInactive.setText("Inactive now");
                holder.activeInactive.setBackgroundColor(Color.RED);
                holder.activeInactive.setTextColor(Color.WHITE);
            } else if (accounts.getIsActive() == 1) {
                holder.activeInactive.setText("Active");
                holder.activeInactive.setBackgroundColor(
                        ContextCompat.getColor(holder.itemView.getContext(), R.color.green)
                );
                holder.activeInactive.setTextColor(Color.BLACK);

            }
            // Set click listener for status update
            holder.activeInactive.setOnClickListener(v -> {
                SessionManager sessionManager = new SessionManager(context);
                String rawToken = sessionManager.getToken();
                String token = rawToken != null && !rawToken.startsWith("Bearer ") ? "Bearer " + rawToken : rawToken;
                if (token == null || token.isEmpty()) {
                    Toast.makeText(context, "Token not found. Please login again.", Toast.LENGTH_SHORT).show();
                    return;
                }
                ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
                apiService.updateAccountStatus(token, accounts.getId()).enqueue(new Callback<LogoutResponse>() {
                    @Override
                    public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                        if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                            // Toggle isActive value
                            if (accounts.getIsActive() != null) {
                                accounts.setIsActive(accounts.getIsActive() == 0 ? 1 : 0);
                                notifyItemChanged(holder.getAdapterPosition());
                            }
                            Toast.makeText(context, "Status updated", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<LogoutResponse> call, Throwable t) {
                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }

        // Only allow expand/collapse if not author account
        holder.itemView.setOnClickListener(v -> {
            if (isAuthorAccount) return;
            if (isExpanded) {
                expandedPositions.remove(position);
            } else {
                expandedPositions.add(position);
            }
            notifyItemChanged(position);
        });
    }

    // Smooth expand animation
    private void expandView(final View view) {
        view.measure(View.MeasureSpec.makeMeasureSpec(view.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        final int targetHeight = view.getMeasuredHeight();
        view.getLayoutParams().height = 0;
        view.setVisibility(View.VISIBLE);
        ValueAnimator animator = ValueAnimator.ofInt(0, targetHeight);
        animator.setDuration(300);
        animator.addUpdateListener(animation -> {
            view.getLayoutParams().height = (int) animation.getAnimatedValue();
            view.requestLayout();
        });
        animator.start();
    }

    // Smooth collapse animation
    private void collapseView(final View view) {
        final int initialHeight = view.getMeasuredHeight();
        ValueAnimator animator = ValueAnimator.ofInt(initialHeight, 0);
        animator.setDuration(300);
        animator.addUpdateListener(animation -> {
            int value = (int) animation.getAnimatedValue();
            view.getLayoutParams().height = value;
            view.requestLayout();
            if (value == 0) {
                view.setVisibility(View.GONE);
            }
        });
        animator.start();
    }

    @Override
    public int getItemCount() {
        return account.size();
    }

    public class AccountsViewHolder extends RecyclerView.ViewHolder {
        private TextView account_type_badge, accountType_tv, accountNum_tv,amount_tv,createdAt_tv, accountHolder;
        Button transferOwnership_btn;
        ImageView billPrint;
        com.google.android.material.button.MaterialButton activeInactive;
        LinearLayout expandableLayout;
        public AccountsViewHolder(@NonNull View itemView) {
            super(itemView);
            account_type_badge = itemView.findViewById(R.id.account_type_badge);
            accountType_tv = itemView.findViewById(R.id.accountType_tv);
            accountNum_tv = itemView.findViewById(R.id.accountNum_tv);
            amount_tv = itemView.findViewById(R.id.amount_tv);
            createdAt_tv = itemView.findViewById(R.id.createdAt_tv);
            accountHolder = itemView.findViewById(R.id.accountHolder_tv);
            transferOwnership_btn = itemView.findViewById(R.id.transferOwnership_btn);
            billPrint = itemView.findViewById(R.id.billPrint);
            activeInactive = itemView.findViewById(R.id.active_inactive);
            expandableLayout = itemView.findViewById(R.id.expandable_layout);
        }
    }

    // Add printAccount logic similar to Show_bill_adapter
    private void printAccount(Integer accountId) {
        SessionManager sessionManager = new SessionManager(context);
        String rawToken = sessionManager.getToken();
        String token = rawToken != null && !rawToken.startsWith("Bearer ") ? "Bearer " + rawToken : rawToken;
        if (token == null || token.isEmpty()) {
            Toast.makeText(context, "Token not found. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (accountId == null) {
            Toast.makeText(context, "Account ID not found", Toast.LENGTH_SHORT).show();
            return;
        }
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.printAccount(token, accountId).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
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
        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter("Account Report");
        PrintAttributes.Builder builder = new PrintAttributes.Builder();
        builder.setMediaSize(PrintAttributes.MediaSize.ISO_A4);
        builder.setResolution(new PrintAttributes.Resolution("pdf", Context.PRINT_SERVICE, 600, 600));
        builder.setMinMargins(PrintAttributes.Margins.NO_MARGINS);
        PrintJob printJob = printManager.print("Account Report", printAdapter, builder.build());
        Toast.makeText(context, "Opening Report...", Toast.LENGTH_SHORT).show();
    }
}
