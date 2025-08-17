package com.innovationit.fulgazipilotassociation.api;


import com.innovationit.fulgazipilotassociation.account_dropdown.AccountDropDownResponse;
import com.innovationit.fulgazipilotassociation.accounts.AccountResponse;
import com.innovationit.fulgazipilotassociation.model.committee.CommitteeResponse;
import com.innovationit.fulgazipilotassociation.member_model.WaitingMemResponse;
import com.innovationit.fulgazipilotassociation.model.committee.UpdateCommitteeResponse;
import com.innovationit.fulgazipilotassociation.model.committeeprofile.CommitteeProfileResponse;
import com.innovationit.fulgazipilotassociation.model.role_assign.AssigedRoleListResponse;
import com.innovationit.fulgazipilotassociation.model.role_assign.designation.DesignationResponse;
import com.innovationit.fulgazipilotassociation.model.role_assign.membership.membershipResponse;
import com.innovationit.fulgazipilotassociation.model.role_list.RoleListResponse;
import com.innovationit.fulgazipilotassociation.model.user_drop_down.User_Dropdown_response;
import com.innovationit.fulgazipilotassociation.notice.NoticeResponse;
import com.innovationit.fulgazipilotassociation.notice.NoticeResponseSimple;
import com.innovationit.fulgazipilotassociation.payment_method.PaymentMethodResponse;
import com.innovationit.fulgazipilotassociation.showbill.ShowBillResponse;
import com.innovationit.fulgazipilotassociation.transaction.TransactionResponse;
import com.innovationit.fulgazipilotassociation.events.EventsResponse;
import com.innovationit.fulgazipilotassociation.login.LoginResponse;
import com.innovationit.fulgazipilotassociation.login.LogoutResponse;
import com.innovationit.fulgazipilotassociation.memberProfile.MemberProfileResponse;
import com.innovationit.fulgazipilotassociation.member_model.MemberResponse;
import com.innovationit.fulgazipilotassociation.register.RegisterResponse;
import com.innovationit.fulgazipilotassociation.updateProfile.UpdateProfileResponse;
import com.innovationit.fulgazipilotassociation.user_dropdown.UserDropdownResponse;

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
import retrofit2.http.Body;
import retrofit2.http.Query;

public interface ApiService {

//    Fetch all Member (active = 0 , waiting = 1)
    @FormUrlEncoded
    @POST("members")
    Call<MemberResponse> fetchMembers(@Field("is_active") int is_active,
                                      @Field("search") String search);

//    Fetch all Committee
    @POST("committee")
    Call<CommitteeResponse> fetchCommitee();

//    login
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
            @Part("memberships[]") RequestBody memberships[]
    );

//    Member Profile
    @GET("member/profile")
    Call<MemberProfileResponse> getMemberProfile(@Header("Authorization") String token);
//    fetch All events
    @GET("events")
    Call<EventsResponse> fetchEvents(@Header("Authorization") String token);


    //Update member profile
    @Multipart
    @POST("member/update")
    Call<UpdateProfileResponse> updateProfile(
            @Header("Authorization") String token,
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
            @Part("emergency_phone") RequestBody emergency_phone,
            @Part("education") RequestBody education,
            @Part("company_or_business_name") RequestBody company_or_business_name,
            @Part("company_or_business_address") RequestBody company_or_business_address,
            @Part("designation") RequestBody designation,
            @Part("is_expatic") RequestBody is_expatic,
            @Part MultipartBody.Part image);

    @POST("logout")
    Call<LogoutResponse> logout(
            @Header("Authorization") String token);

    //Fetch all account
    @POST("accounts")
    Call<AccountResponse> getAccount(
            @Header("Authorization") String token);

    //fetch all transaction
    @FormUrlEncoded
    @POST("transactions")
    Call<TransactionResponse> getTransactions(@Header("Authorization") String token,
                                          @Field("from") String from,
                                          @Field("to") String to);

    //Generate a bill
    @FormUrlEncoded
    @POST("bill/store")
    Call<LogoutResponse> generateBill(@Header("Authorization") String token,
                                      @Field("account_id") int account_id,
                                      @Field("last_date") String last_date,
                                      @Field("month") String month,
                                      @Field("year") String year,
                                      @Field("mark") String mark);

    //update a bill
    @FormUrlEncoded
    @POST("bill/update")
    Call<LogoutResponse> updateBill(@Header("Authorization") String token,
                                      @Field("id") int id,
                                      @Field("last_date") String last_date,
                                      @Field("month") String month,
                                      @Field("year") String year,
                                      @Field("mark") String mark);


    //fetch all bill (paid = 1 && unpaid = 0)
    @FormUrlEncoded
    @POST("bills")
    Call<ShowBillResponse> fetchAllBill(@Header("Authorization") String token,
                                        @Field("is_paid") int isPaid,
                                        @Field("search") String search);
    //Update member status (active a waiting member)
    @FormUrlEncoded
    @POST("member/update_status")
    Call<WaitingMemResponse> updateMemberStatus(@Header("Authorization") String token,
                                               @Field("id") int id);

    @FormUrlEncoded
    @POST("member/delete")
    Call<LogoutResponse> deleteMember(@Header("Authorization") String token, @Field("id") int id);

    //fetch all notice
    @FormUrlEncoded
    @POST("notices")
    Call<NoticeResponse> getNotices(@Header("Authorization") String token,
                                    @Field("search") String search,
                                    @Field("from") String from,
                                    @Field("to") String to);

    @GET("notices")
    Call<NoticeResponseSimple> fetchNotices(@Header("Authorization") String token);

    //Update a committee
    @Multipart
    @POST("committee/update")
    Call<UpdateCommitteeResponse> updateCommittee(
            @Header("Authorization") String token,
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

    @POST("account_dropDownList")
    Call<AccountDropDownResponse> AccountDropDown();

    @FormUrlEncoded
    @POST("report_print")
    Call<ResponseBody> report_print(
            @Header("Authorization") String token,
            @Field("from") String from,
            @Field("to") String to);

    @FormUrlEncoded
    @POST("bill_print")
    Call<ResponseBody> bill_print(
            @Header("Authorization") String token,
            @Field("bill_id") int bill_id);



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
    @POST("bill/payment")
    Call<LogoutResponse> createNewCollection(
            @Header("Authorization") String token,
            @Field("id") int id,
            @Field("payment_method") int payment_method,
            @Field("note") String note);

    @FormUrlEncoded
    @POST("event/delete_image")
    Call<DeleteImageResponse> deleteEventImages(
        @Header("Authorization") String bearerToken,
        @Field("id") int eventId,
        @Field("image_file_name[]") List<String> imageFileNames
    );


    @Multipart
    @POST("committee/register")
    Call<LogoutResponse> storeCommittee(
            @Header("Authorization") String token,
            @Part("member_id") RequestBody member_id,
            @Part("designation_id") RequestBody designation_id,
            @Part("facebook_url") RequestBody facebook_url,
            @Part("instagram_url") RequestBody instagram_url,
            @Part("twitter_url") RequestBody twitter_url);



    @FormUrlEncoded
    @POST("ownership_transer")
    Call<LogoutResponse> transferOwnership( @Header("Authorization") String token,
                                             @Field("account_id") int account_id,
                                             @Field("ex_owner") int ex_owner,
                                             @Field("current_owner") int current_owner);


    @GET("dropDownList")
    Call<UserDropdownResponse> UserDropdown();


///                        Role assign
    @FormUrlEncoded
    @POST("assigned_role")
    Call<AssigedRoleListResponse> fetchAssignedRole(@Header("Authorization") String token, @Field("search") String search);



///                   Role List
    @FormUrlEncoded
    @POST("roles")
    Call<RoleListResponse> fetchRoles(@Header("Authorization") String token, @Field("search") String search);

    @FormUrlEncoded
    @POST("role_delete")
    Call<LogoutResponse> deleteRole(@Header("Authorization") String token, @Field("id") int id);

    @POST("role_update")
    Call<LogoutResponse> updateRole(@Header("Authorization") String token, @Body UpdateRoleRequest request);

    @FormUrlEncoded
    @POST("role_store")
    Call<LogoutResponse> createRole(
        @Header("Authorization") String token,
        @Field("name") String name,
        @Field("permission[]") List<String> permissions
    );

    @POST("designations")
    Call<DesignationResponse> fetchDesignations(
        @Header("Authorization") String token ,
        @Query("from_year") Integer from_year ,
        @Query("to_year") Integer to_year
    );

    @FormUrlEncoded
    @POST("update_designation")
    Call<LogoutResponse> updateDesignation(
        @Header("Authorization") String token,
        @Field("id") int id,
        @Field("name") String name,
        @Query("from_year") int fromYear,
        @Query("to_year") int toYear
    );
    @FormUrlEncoded
    @POST("designation_delete")
    Call<LoginResponse> deleteDesignation( @Header("Authorization") String token,
                                           @Field("id") int id);
    @FormUrlEncoded
    @POST("store_designation")
    Call<LogoutResponse> newDesignation(
            @Header("Authorization") String token,
            @Field("name") String name,
            @Field("from_year") int from_year,
            @Field("to_year") int to_year
    );

    @FormUrlEncoded
    @POST("account_details")
    Call<ResponseBody> printAccount(@Header("Authorization") String token,
                                    @Field("id") int id);

    @FormUrlEncoded
    @POST("account_status_update")
    Call<LogoutResponse> updateAccountStatus(@Header("Authorization") String token,
                                             @Field("id") int id);
    
    @GET("memberships")
    Call<membershipResponse> fetchMembership();

    @FormUrlEncoded
    @POST("membership_status_update")
    Call<LogoutResponse> updateMembershipStatus(@Header("Authorization") String token,
                                                @Field("id") int id);

    @FormUrlEncoded
    @POST("membership_update")
    Call<LogoutResponse> membershipUpdate(@Header("Authorization") String token,
                                           @Field("id") int id,
                                          @Field("name") String name,
                                          @Field("expiry_time") int expiry_time);

    @FormUrlEncoded
    @POST("role_assign")
    Call<LogoutResponse> assignToUser(@Header("Authorization") String token,
                                      @Field("id") int id,
                                      @Field("role[]") List<String> roles);

    @GET("user_dropDownList")
    Call<User_Dropdown_response> userDropDownList() ;

    @FormUrlEncoded
    @POST("revoke_role")
    Call<LogoutResponse> revokeRole(@Header("Authorization") String token,
                                    @Field("id") int id,
                                    @Field("role[]") List<String> roles);


    @FormUrlEncoded
    @POST("membership_store")
    Call<LogoutResponse> addMembership(@Header("Authorization") String token,
                                       @Field("name") String name,
                                       @Field("bill_amount") int bill_amount,
                                       @Field("expiry_time") int expiry_time);
    @FormUrlEncoded
    @POST("change_password")
    Call<LogoutResponse> changePassword(@Header("Authorization") String token,
                                        @Field("current_password") String current_password,
                                        @Field("new_password") String new_password);

    @GET("committee/periods")
    Call<com.innovationit.fulgazipilotassociation.model.desig_period.DesignationResponse> getPeriods(@Header("Authorization") String token) ;


    
}
