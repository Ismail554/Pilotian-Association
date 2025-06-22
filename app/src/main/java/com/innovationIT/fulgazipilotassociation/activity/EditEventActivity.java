package com.innovationIT.fulgazipilotassociation.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.events.Datum;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditEventActivity extends AppCompatActivity {


    private static final int PICK_IMAGES_REQUEST = 1;
    private static final int STORAGE_PERMISSION_CODE = 101;

    private EditText etEventName, etDescription;
    private Button btnSelectImages, btnSubmit;
    private ImageView ev_image;
    private List<Uri> selectedImageUris = new ArrayList<>();
    private SessionManager sessionManager;
    private int id;
    private String eventName,eventDescription;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_event);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etEventName = findViewById(R.id.etEventName);
        etDescription = findViewById(R.id.etDescription);
        btnSelectImages = findViewById(R.id.btnSelectImages);
        btnSubmit = findViewById(R.id.btnSubmit);
        ev_image = findViewById(R.id.ev_image);

        Intent intent = getIntent();

        if (intent != null && intent.hasExtra("event")) {
            Datum events = (Datum) intent.getSerializableExtra("event");
            id = events.getId();
            eventName = events.getEventName();
            eventDescription = events.getDescription();

            if (events.getImage() != null) {
                Glide.with(this)
                        .load(events.getImage())
                        .placeholder(R.drawable.ic_profile)
                        .error(R.drawable.gallery_vec)
                        .into(ev_image);
            } else {
               ev_image.setImageResource(R.drawable.gallery_vec);
            }
        }

        etEventName.setText(eventName);
        etDescription.setText(eventDescription);
        btnSelectImages.setOnClickListener(v -> checkPermissionAndSelectImages());
        btnSubmit.setOnClickListener(v -> submitEvent());
    }

    private void checkPermissionAndSelectImages() {
        // For Android 10 (API 29) and above, we don't need READ_EXTERNAL_STORAGE for gallery access
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selectImages();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                selectImages();
            } else {
                // Check if we should show explanation
                if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                        Manifest.permission.READ_EXTERNAL_STORAGE)) {
                    new AlertDialog.Builder(this)
                            .setTitle("Permission needed")
                            .setMessage("This permission is needed to select images from your gallery")
                            .setPositiveButton("OK", (dialog, which) ->
                                    requestStoragePermission())
                            .setNegativeButton("Cancel", (dialog, which) ->
                                    dialog.dismiss())
                            .create().show();
                } else {
                    requestStoragePermission();
                }
            }
        }
    }

    private void requestStoragePermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                STORAGE_PERMISSION_CODE);
    }

    private void selectImages() {
        try {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Select Images"), PICK_IMAGES_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "Error opening gallery: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                selectImages();
            } else {
                Toast.makeText(this, "Permission denied. You can't select images without this permission.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGES_REQUEST && resultCode == RESULT_OK) {
            if (data.getClipData() != null) {
                // Multiple images selected
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    selectedImageUris.add(imageUri);
                }
            } else if (data.getData() != null) {
                // Single image selected
                selectedImageUris.add(data.getData());
            }
            Toast.makeText(this, "Selected " + selectedImageUris.size() + " images", Toast.LENGTH_SHORT).show();
        }
    }

    private void submitEvent() {
        String eventName = etEventName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (eventName.isEmpty()) {
            etEventName.setError("Event name is required");
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Description is required");
            return;
        }

        // Create request body for text fields
        RequestBody eventNameBody = RequestBody.create(MediaType.parse("text/plain"), eventName);
        RequestBody descriptionBody = RequestBody.create(MediaType.parse("text/plain"), description);
        RequestBody idBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(id));

        // Prepare image parts
        List<MultipartBody.Part> imageParts = new ArrayList<>();
        for (Uri imageUri : selectedImageUris) {
            try {
                String filePath = getRealPathFromUri(imageUri);
                if (filePath != null) {
                    File file = new File(filePath);
                    RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
                    MultipartBody.Part part = MultipartBody.Part.createFormData("image[]", file.getName(), requestFile);
                    imageParts.add(part);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<LogoutResponse> call = apiService.editEvent("Bearer " +savedToken,idBody,eventNameBody, descriptionBody, imageParts);

        call.enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LogoutResponse eventResponse = response.body();
                    if (eventResponse.getStatus().equals("success")) {
                        Toast.makeText(EditEventActivity.this, "Updated successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(EditEventActivity.this,
                                "Failed: " + eventResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(EditEventActivity.this, "Failed to update event", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(EditEventActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getRealPathFromUri(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor == null) return null;
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String path = cursor.getString(column_index);
        cursor.close();
        return path;
    }
}