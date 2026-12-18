
package com.example.smartgrocery;

import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

public class CaptureImageActivity extends AppCompatActivity {

    private Button buttonCapture;
    private ImageView imageLatest;
    private TextView textNoImages;
    private LinearLayout layoutSavedImages;

    private File pendingImageFile;
    private Uri pendingImageUri;

    private File imagesDirectory;

    private ActivityResultLauncher<Uri> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_capture_image);

        buttonCapture = findViewById(R.id.buttonCapture);
        imageLatest = findViewById(R.id.imageLatest);
        textNoImages = findViewById(R.id.textNoImages);
        layoutSavedImages = findViewById(R.id.layoutSavedImages);

        // App-private internal storage directory
        imagesDirectory = new File(getFilesDir(), "product_images");

        if (!imagesDirectory.exists() && !imagesDirectory.mkdirs()) {
            Toast.makeText(this,
                    "Could not create image storage folder",
                    Toast.LENGTH_LONG).show();
            buttonCapture.setEnabled(false);
            return;
        }

        // Launch the camera and save the image to the supplied URI
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && pendingImageFile != null
                            && pendingImageFile.exists()
                            && pendingImageFile.length() > 0) {

                        Toast.makeText(this,
                                "Image saved successfully",
                                Toast.LENGTH_SHORT).show();

                    } else {
                        // Remove an empty/unfinished image after cancellation
                        if (pendingImageFile != null
                                && pendingImageFile.exists()
                                && pendingImageFile.length() == 0) {
                            pendingImageFile.delete();
                        }

                        Toast.makeText(this,
                                "Image capture cancelled or failed",
                                Toast.LENGTH_SHORT).show();
                    }

                    pendingImageFile = null;
                    pendingImageUri = null;
                    loadSavedImages();
                }
        );

        buttonCapture.setOnClickListener(v -> openCamera());

        loadSavedImages();
    }

    private void openCamera() {
        try {
            String timestamp = new SimpleDateFormat(
                    "yyyyMMdd_HHmmss",
                    Locale.getDefault()
            ).format(new Date());

            pendingImageFile = new File(
                    imagesDirectory,
                    "IMG_" + timestamp + ".jpg"
            );

            if (!pendingImageFile.createNewFile()) {
                Toast.makeText(this,
                        "Could not create image file",
                        Toast.LENGTH_SHORT).show();
                pendingImageFile = null;
                return;
            }

            pendingImageUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    pendingImageFile
            );

            cameraLauncher.launch(pendingImageUri);

        } catch (IOException | IllegalArgumentException e) {
            if (pendingImageFile != null) {
                pendingImageFile.delete();
            }

            pendingImageFile = null;
            pendingImageUri = null;

            Toast.makeText(this,
                    "Unable to open camera: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadSavedImages() {
        layoutSavedImages.removeAllViews();

        File[] files = imagesDirectory.listFiles(
                (dir, name) -> name.toLowerCase(Locale.ROOT)
                        .endsWith(".jpg")
        );

        if (files == null || files.length == 0) {
            imageLatest.setImageDrawable(null);
            imageLatest.setBackgroundColor(0xFFEEEEEE);
            imageLatest.setVisibility(ImageView.VISIBLE);
            textNoImages.setVisibility(TextView.VISIBLE);
            return;
        }

        // Most recently saved image first
        Arrays.sort(files,
                (file1, file2) ->
                        Long.compare(file2.lastModified(),
                                file1.lastModified()));

        textNoImages.setVisibility(TextView.GONE);

        // Display the newest photo in the large preview
        imageLatest.setImageURI(Uri.fromFile(files[0]));

        // Display all saved photos in the list
        for (File file : files) {
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(android.view.Gravity.CENTER_VERTICAL);
            item.setPadding(0, 8, 0, 8);

            ImageView thumbnail = new ImageView(this);
            thumbnail.setImageURI(Uri.fromFile(file));
            thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumbnail.setContentDescription("Saved grocery image");

            LinearLayout.LayoutParams imageParams =
                    new LinearLayout.LayoutParams(100, 100);
            thumbnail.setLayoutParams(imageParams);

            TextView fileName = new TextView(this);
            fileName.setText(file.getName());
            fileName.setTextSize(14);
            fileName.setPadding(12, 0, 0, 0);

            LinearLayout.LayoutParams textParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    );
            fileName.setLayoutParams(textParams);

            item.addView(thumbnail);
            item.addView(fileName);

            layoutSavedImages.addView(item);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh in case the activity returns to the foreground
        if (imagesDirectory != null && layoutSavedImages != null) {
            loadSavedImages();
        }
    }
}
