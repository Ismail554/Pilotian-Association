package com.innovationIT.fulgazipilotassociation.api;


import com.innovationIT.fulgazipilotassociation.account_dropdown.AccountDropDownResponse;
import com.innovationIT.fulgazipilotassociation.accounts.AccountResponse;
import com.innovationIT.fulgazipilotassociation.model.committee.CommitteeResponse;
import com.innovationIT.fulgazipilotassociation.member_model.WaitingMemResponse;
import com.innovationIT.fulgazipilotassociation.model.committee.UpdateCommitteeResponse;
import com.innovationIT.fulgazipilotassociation.model.committeeprofile.CommitteeProfileResponse;
import com.innovationIT.fulgazipilotassociation.notice.NoticeResponse;
import com.innovationIT.fulgazipilotassociation.payment_method.PaymentMethodResponse;
import com.innovationIT.fulgazipilotassociation.showbill.ShowBillResponse;
import com.innovationIT.fulgazipilotassociation.transaction.TransactionResponse;
import com.innovationIT.fulgazipilotassociation.events.EventsResponse;
import com.innovationIT.fulgazipilotassociation.login.LoginResponse;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.memberProfile.MemberProfileResponse;
import com.innovationIT.fulgazipilotassociation.member_model.MemberResponse;
import com.innovationIT.fulgazipilotassociation.register.RegisterResponse;
import com.innovationIT.fulgazipilotassociation.updateProfile.UpdateProfileResponse;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    @FormUrlEncoded
    @POST("members")
    Call<MemberResponse> fetchMembers(@Field("is_active") int is_active,
                                      @Field("search") String search);


    @POST("committee")
    Call<CommitteeResponse> fetchCommitee();


    @FormUrlEncoded
    @POST("login")
    Call<LoginResponse> loginUser(@Field("phone") String phone,
                                  @Field("password") String password,
                                  @Field("device_token") String deviceToken);


    //Register new member
    @Multipart
    @POST("register")
    Call<RegisterResponse> registerUser(
            @Part MultipartBody.Part image, // For the profile image
            @Part("name") RequestBody name,
            @Part("phone") RequestBody phone,
            @Part("emergency_phone") RequestBody emergency_phone,
            @Part("father_name") RequestBody father_name,
            @Part("mother_name") RequestBody mother_name,
            @Part("gender") RequestBody gender,
            @Part("dob") RequestBody dob,
            @Part("blood_group") RequestBody blood_group,
            @Part("email") RequestBody email,
            @Part("present_address") RequestBody present_address,
            @Part("permanent_address") RequestBody permanent_address,
            @Part("nid_or_birth_or_pass_no") RequestBody nid_or_birth_or_pass_no,
            @Part("education") RequestBody education,
            @Part("company_or_business_name") RequestBody company_or_business_name,
            @Part("company_or_business_address") RequestBody company_or_business_address,
            @Part("designation") RequestBody designation,
            @Part("nomini_name") RequestBody nomini_name,
            @Part("is_expatic") RequestBody is_expatic,
            @Part("rel_with_nomini") RequestBody rel_with_nomini,
            @Part("nomini_identity_no") RequestBody nomini_identity_no,
            @Part("nomini_phone") RequestBody nomini_phone,
            @Part("password") RequestBody password
    );


    @GET("member/profile")
    Call<MemberProfileResponse> getMemberProfile(@Header("Authorization") String token);

    @GET("events")
    Call<EventsResponse> fetchEvents();


    @GET("committee")
    Call<CommitteeResponse> fetchCommittee();


    //Update member profile
    @FormUrlEncoded
    @Multipart
    @POST("members/update")
    Call<UpdateProfileResponse> updateProfile(
            @Part("id") RequestBody id,
            @Part("name") RequestBody name,
            @Part("phone") RequestBody phone,
            @Part("father_name") RequestBody father_name,
            @Part("mother_name") RequestBody mother_name,
            @Part("gender") RequestBody gender,
            @Part("dob") RequestBody dob,
            @Part("blood_group") RequestBody blood_group,
            @Part("email") RequestBody email,
            @Part("present_address") RequestBody present_address,
            @Part("permanent_address") RequestBody permanent_address,
            @Part("emergency_phone") RequestBody emergency_phone,
            @Part("education") RequestBody education,
            @Part("company_or_business_name") RequestBody company_or_business_name,
            @Part("company_or_business_address") RequestBody company_or_business_address,
            @Part("designation") RequestBody designation,
            @Part("nomini_name") RequestBody nomini_name,
            @Part("is_expatic") RequestBody is_expatic,
            @Part MultipartBody.Part image);

    @POST("logout")
    Call<LogoutResponse> logout(
            @Header("Authorization") String token);


    @POST("accounts")
    Call<AccountResponse> getAccount(
            @Header("Authorization") String token);

    @FormUrlEncoded
    @POST("transactions")
    Call<TransactionResponse> getTransactions(@Header("Authorization") String token,
                                          @Field("from") String from,
                                          @Field("to") String to);


    @FormUrlEncoded
    @POST("bill/store")
    Call<LogoutResponse> generateBill(@Header("Authorization") String token,
                                      @Field("member_id") int member_id,
                                      @Field("last_date") String last_date,
                                      @Field("month") String month,
                                      @Field("year") String year,
                                      @Field("mark") String mark);


    @FormUrlEncoded
    @POST("bill/update")
    Call<LogoutResponse> updateBill(@Header("Authorization") String token,
                                      @Field("id") int id,
                                      @Field("last_date") String last_date,
                                      @Field("month") String month,
                                      @Field("year") String year,
                                      @Field("mark") String mark);



    @FormUrlEncoded
    @POST("bills")
    Call<ShowBillResponse> fetchAllBill(@Header("Authorization") String token,
                                        @Field("is_paid") int isPaid,
                                        @Field("search") String search);

    @FormUrlEncoded
    @POST("member/update_status")
    Call<WaitingMemResponse> updateMemberStatus(@Field("id") int id);


    @FormUrlEncoded
    @POST("notices")
    Call<NoticeResponse> getNotices(@Header("Authorization") String token,
                                    @Field("search") String search,
                                    @Field("from") String from,
                                    @Field("to") String to);


    @Multipart
    @POST("committee/update")
    Call<UpdateCommitteeResponse> updateCommittee(
            @Part("id") RequestBody id,
            @Part("name") RequestBody name,
            @Part("father_name") RequestBody father_name,
            @Part("mother_name") RequestBody mother_name,
            @Part("gender") RequestBody gender,
            @Part("dob") RequestBody dob,
            @Part("blood_group") RequestBody blood_group,
            @Part("email") RequestBody email,
            @Part("present_address") RequestBody present_address,
            @Part("permanent_address") RequestBody permanent_address,
            @Part("designation") RequestBody designation,
            @Part("education") RequestBody education,
            @Part MultipartBody.Part image);

    @Multipart
    @POST("event/store")
    Call<LogoutResponse> createEvent(
            @Header("Authorization") String token,
            @Part("event_name") RequestBody eventName,
            @Part("description") RequestBody description,
            @Part List<MultipartBody.Part> images
    );

    @Multipart
    @POST("event/update")
    Call<LogoutResponse> editEvent(
            @Header("Authorization") String token,
            @Part("id") RequestBody id,
            @Part("event_name") RequestBody eventName,
            @Part("description") RequestBody description,
            @Part List<MultipartBody.Part> images
    );

    @FormUrlEncoded
    @POST("event/delete")
    Call<LogoutResponse> deleteEvent(@Header("Authorization") String token,
                                     @Field("id") int id);


    @Multipart
    @POST("notice/store")
    Call<LogoutResponse> createNotice(
            @Header("Authorization") String token,
            @Part("title") RequestBody title,
            @Part("description") RequestBody description,
            @Part List<MultipartBody.Part> images
    );

    @Multipart
    @POST("notice/update")
    Call<LogoutResponse> editNotice(
            @Header("Authorization") String token,
            @Part("id") RequestBody id,
            @Part("title") RequestBody title,
            @Part("description") RequestBody description,
            @Part List<MultipartBody.Part> images
    );

    @FormUrlEncoded
    @POST("notice/delete")
    Call<LogoutResponse> deleteNotice(@Header("Authorization") String token,
                                     @Field("id") int id);

    @FormUrlEncoded
    @POST("transaction/store")
    Call<LogoutResponse> createTransaction(
            @Header("Authorization") String token,
            @Field("title") String title,
            @Field("method") int method,
            @Field("amount") double amount,
            @Field("dr_or_cr") int drOrCr,
            @Field("account_id") int accountId);

    @GET("payment_method")
    Call<PaymentMethodResponse> PaymentMethod();

    @GET("account_dropDownList")
    Call<AccountDropDownResponse> AccountDropDown();

    @FormUrlEncoded
    @POST("report_print")
    Call<ResponseBody> report_print(
            @Header("Authorization") String token,
            @Field("from") String from,
            @Field("to") String to);


    @FormUrlEncoded
    @POST("committee/delete")
    Call<LogoutResponse> deleteCommittee(@Header("Authorization") String token,
                                        @Field("id") int id);

    @GET("committee/profile")
    Call<CommitteeProfileResponse> getCommitteeProfile(@Header("Authorization") String token);


    @FormUrlEncoded
    @POST("account_store")
    Call<LogoutResponse> createAccount(@Header("Authorization") String token,
                                       @Field("name") String name);


    @FormUrlEncoded
    @POST("bill_print")
    Call<ResponseBody> bill_print(
            @Header("Authorization") String token,
            @Field("bill_id") int bill_id);


    @FormUrlEncoded
    @POST("bill/payment")
    Call<LogoutResponse> createNewCollection(
            @Header("Authorization") String token,
            @Field("id") int id,
            @Field("payment_method") int payment_method,
            @Field("note") String note);
}
