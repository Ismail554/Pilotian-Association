package com.innovationit.fulgazipilotassociation.adapter;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.RetroficClient;
import com.innovationit.fulgazipilotassociation.activity.EditBillAcitivity;
import com.innovationit.fulgazipilotassociation.api.ApiService;
import com.innovationit.fulgazipilotassociation.login.LogoutResponse;
import com.innovationit.fulgazipilotassociation.payment_method.PaymentMethodResponse;
import com.innovationit.fulgazipilotassociation.showbill.Datum;
import com.innovationit.fulgazipilotassociation.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Bill_unpaid_adapter extends RecyclerView.Adapter<Bill_unpaid_adapter.UnpaidViewHolder> {
    Context context;
    List<Datum> billData;
    private List<com.innovationit.fulgazipilotassociation.payment_method.Datum> paymentMethods = new ArrayList<>();
    private int selectedMethodId = 0;
    SessionManager sessionManager;
    private Dialog activeDialog;
    public Bill_unpaid_adapter(Context context, List<Datum> billData) {
        this.context = context;
        this.billData = billData;
    }


    @NonNull
    @Override
    public Bill_unpaid_adapter.UnpaidViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_unpaid_bills, parent, false);

        return new UnpaidViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Bill_unpaid_adapter.UnpaidViewHolder holder, int position) {
        Datum data = billData.get(position);
        holder.id_name_tv.setText(String.valueOf(data.getName()));
        holder.amount_tv.setText("Amount: "+data.getAmount());
        holder.lastDate_tv.setText(String.valueOf("Last Date: "+data.getLastDate()));
        holder.month_tv.setText(String.valueOf(data.getMonth()));
        holder.year_tv.setText(String.valueOf("Year: "+data.getYear()));
        holder.phone_tv.setText(String.valueOf("Phone: "+data.getPhone()));
        if(data.getMark() != null){
            holder.remark.setText(String.valueOf(" "+data.getMark()));

        }   else {
            holder.remark.setText("No remark available.");
        }

       // holder.payDate_tv.setText("Payment at:  "+String.valueOf(data.getPaymentDate()));


        // Load image using Glide
        if (data.getImage() != null && data.getImage().getUrl() != null && !data.getImage().getUrl().isEmpty()) {
            Glide.with(context)
                    .load(data.getImage().getUrl())
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .into(holder.member_IV);
        } else {
            holder.member_IV.setImageResource(R.drawable.ic_profile);
        }
        holder.update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, EditBillAcitivity.class);
                intent.putExtra("bill",data);
                context.startActivity(intent);
            }
        });
        holder.collectin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                billCollection(data.getId());
            }
        });



    }

    private void billCollection(Integer id) {
        activeDialog = new Dialog(context);
        activeDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        activeDialog.setContentView(R.layout.collection_dialog_layout);
        ImageButton closeButton;
        Spinner paymentMethodSpinner;
        TextInputEditText noteEditText;
        MaterialButton collectionButton;
        paymentMethodSpinner = activeDialog.findViewById(R.id.paymentMethodSpinner);
        noteEditText = activeDialog.findViewById(R.id.noteEditText);
        collectionButton = activeDialog.findViewById(R.id.collectionButton);
        closeButton = activeDialog.findViewById(R.id.closeButton);
        fetchPaymentMethod(paymentMethodSpinner);
        Window window = activeDialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            WindowManager.LayoutParams layoutParams = window.getAttributes();
            layoutParams.gravity = Gravity.TOP;
            layoutParams.y = 0; // Exactly from top
            window.setAttributes(layoutParams);

        }
        activeDialog.show();

        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activeDialog.dismiss();
            }
        });

        collectionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createNewCollection(id,noteEditText.getText().toString().trim());
            }
        });

    }

    private void createNewCollection(Integer id, String note) {
        sessionManager = new SessionManager(context);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.createNewCollection("Bearer "+savedToken,id,selectedMethodId,note).enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LogoutResponse transactionResponse = response.body();
                    if ("success".equals(transactionResponse.getStatus())) {
                        Toast.makeText(context,"বিল কালেকশন সফল হয়েছে।", Toast.LENGTH_SHORT).show();
                        if (activeDialog != null && activeDialog.isShowing()) {
                            activeDialog.dismiss();
                        }

                    } else {
                        Toast.makeText(context,
                                transactionResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context,
                            "পেমেন্ট সফল হয়নি", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(context,
                        "Error!", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void fetchPaymentMethod(Spinner paymentMethodSpinner) {
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<PaymentMethodResponse> call = apiService.PaymentMethod();

        call.enqueue(new Callback<PaymentMethodResponse>() {
            @Override
            public void onResponse(Call<PaymentMethodResponse> call, Response<PaymentMethodResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    paymentMethods = response.body().getData(); // save full list here

                    List<String> methodNames = new ArrayList<>();
                    for (com.innovationit.fulgazipilotassociation.payment_method.Datum m : paymentMethods) methodNames.add(m.getName());

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            context,
                            android.R.layout.simple_spinner_item,
                            methodNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    paymentMethodSpinner.setAdapter(adapter);

                    paymentMethodSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            selectedMethodId = paymentMethods.get(position).getId();
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                            selectedMethodId = 0;
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<PaymentMethodResponse> call, Throwable t) {
                Toast.makeText(context, "পেমেন্ট মেথড লোড সফল হয়নি", Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public int getItemCount() {
        return billData.size();
    }

    public class UnpaidViewHolder extends RecyclerView.ViewHolder {
        TextView id_name_tv, amount_tv, lastDate_tv, month_tv, year_tv, phone_tv, payDate_tv, remark;
        ImageView member_IV;
        MaterialButton update, collectin;
        public UnpaidViewHolder(@NonNull View itemView) {
            super(itemView);
            id_name_tv = itemView.findViewById(R.id.id_name_tv);
            amount_tv = itemView.findViewById(R.id.amount_tv);
            lastDate_tv = itemView.findViewById(R.id.lastDate_tv);
            month_tv = itemView.findViewById(R.id.month_tv);
            year_tv = itemView.findViewById(R.id.year_tv);
            member_IV = itemView.findViewById(R.id.memberImage);
            phone_tv = itemView.findViewById(R.id.phone_tv);
            payDate_tv = itemView.findViewById(R.id.payDate_tv);
            update = itemView.findViewById(R.id.btnUpdate);
            collectin = itemView.findViewById(R.id.btnCollection);
            remark = itemView.findViewById(R.id.remark_tv);
        }
    }
}
