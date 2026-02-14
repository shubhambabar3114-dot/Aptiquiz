package com.bob.quiz1;

// Android Core and UI imports
import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

// AndroidX and App Compat imports
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsControllerCompat;

// ML Kit and CameraX utility imports
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.google.mlkit.vision.objects.DetectedObject;
import com.google.mlkit.vision.objects.ObjectDetection;
import com.google.mlkit.vision.objects.ObjectDetector;
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions;

// Your App-specific imports
import com.bob.quiz1.Adapters.QuestionPaletteAdapter;
import com.bob.quiz1.Models.HistoryModel;
import com.bob.quiz1.Models.QuestionsModel;
import com.bob.quiz1.databinding.ActivityQuestionsBinding;

// Java utility imports
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@SuppressWarnings("deprecation")
public class QuestionsActivity extends AppCompatActivity implements QuestionPaletteAdapter.OnQuestionClickListener {

    // --- UI and Quiz State Variables ---
    ActivityQuestionsBinding binding;
    ArrayList<QuestionsModel> list;
    private int count = 0, position = 0;
    private long questionTime;
    private long timeLeft;
    CountDownTimer timer;
    private Dialog loadingDialog;
    private DbHelper dbHelper;
    private String subCategoryId;
    private String categoryName;
    private String subCategoryName;
    private QuestionPaletteAdapter paletteAdapter;

    // --- Selection and Navigation Variables ---
    private RadioButton currentSelectedOption = null;
    private boolean isCurrentQuestionAnswered = false;

    // --- AI Proctoring Variables ---
    private boolean useCamera;
    private boolean isCheatingDetected = false;
    private String violationReason = "";
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 101;
    private ExecutorService cameraExecutor;
    private FaceDetector faceDetector;
    private ObjectDetector objectDetector;
    private long lastLookAwayTime = 0;
    private long firstMultipleFaceTime = 0;
    private long noFaceDetectedTime = 0;
    private static final String TAG = "Proctoring";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuestionsBinding.inflate(getLayoutInflater());
        setStatusBarColor();
        setContentView(binding.getRoot());

        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.loading_dialog);
        loadingDialog.setCancelable(false);
        loadingDialog.show();

        dbHelper = new DbHelper(this);
        list = new ArrayList<>();

        subCategoryId = getIntent().getStringExtra("subCategoryId");
        categoryName = getIntent().getStringExtra("categoryName");
        subCategoryName = getIntent().getStringExtra("subCategoryName");
        useCamera = getIntent().getBooleanExtra("useCamera", false);

        list = dbHelper.getQuestions(subCategoryId);

        if (list.isEmpty()) {
            loadingDialog.dismiss();
            handleNoQuestions();
            return;
        }

        questionTime = list.size();

        paletteAdapter = new QuestionPaletteAdapter(this, list.size(), this);
        binding.questionPaletteRv.setAdapter(paletteAdapter);

        startTimer();
        loadingDialog.dismiss();

        setupQuiz();
        if (useCamera) {
            initializeProctoring();
        }
    }

    private void setupQuiz() {
        timer.start();

        for (int i = 0; i < binding.optionContainer.getChildCount(); i++) {
            View child = binding.optionContainer.getChildAt(i);
            if (child instanceof RadioButton) {
                child.setOnClickListener(view -> selectOption((RadioButton) view));
            }
        }

        loadQuestion(position);

        binding.btnNext.setOnClickListener(view -> handleNextButton());
        binding.btnSubmit.setOnClickListener(view -> goToScore());
    }

    private void loadQuestion(int pos) {
        position = pos;

        QuestionsModel currentQ = list.get(position);
        isCurrentQuestionAnswered = currentQ.getUserSelectedAnswer() != null;
        currentSelectedOption = null;

        binding.btnNext.setText(isCurrentQuestionAnswered ? "Next Question" : "Submit");

        // Clear visual selection
        binding.optionContainer.clearCheck();
        enableOption(true);

        // Reset animation count
        count = 0;
        playAnimation(binding.question, 0, currentQ.getQuestion());

        paletteAdapter.setCurrentQuestion(position);
    }

    // Helper to visually restore the user's previous answer
    private void restoreUserSelection(QuestionsModel currentQ) {
        String savedAns = currentQ.getUserSelectedAnswer();
        if (savedAns != null) {
            for (int i = 0; i < binding.optionContainer.getChildCount(); i++) {
                View child = binding.optionContainer.getChildAt(i);
                if (child instanceof RadioButton) {
                    RadioButton rb = (RadioButton) child;
                    if (rb.getText().toString().trim().equals(savedAns)) {
                        // Visually select it without triggering logic loop
                        rb.setChecked(true);

                        // Visual style for selected
                        rb.setBackgroundResource(R.drawable.btn_rounded);
                        rb.setTextColor(Color.WHITE);
                        rb.setButtonTintList(ColorStateList.valueOf(Color.WHITE));

                        currentSelectedOption = rb;
                        break;
                    }
                }
            }
            // Ensure unselected options look correct (black text)
            for (int i = 0; i < binding.optionContainer.getChildCount(); i++) {
                View child = binding.optionContainer.getChildAt(i);
                if (child instanceof RadioButton) {
                    RadioButton rb = (RadioButton) child;
                    if (rb != currentSelectedOption) {
                        rb.setBackgroundResource(R.drawable.btn_option_bg);
                        rb.setTextColor(Color.BLACK);
                        rb.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                    }
                }
            }
        }
    }

    private void handleNextButton() {
        if (isCheatingDetected) return;

        if (!isCurrentQuestionAnswered) {
            if (currentSelectedOption != null) {
                submitAnswer();
            } else {
                Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show();
            }
        } else {
            int nextPosition = position + 1;
            if (nextPosition < list.size()) {
                loadQuestion(nextPosition);
            } else {
                boolean allAnswered = true;
                for(QuestionsModel q : list) {
                    if(q.getUserSelectedAnswer() == null) {
                        allAnswered = false;
                        break;
                    }
                }

                if(allAnswered) {
                    goToScore();
                } else {
                    Toast.makeText(this, "Some questions are skipped. Use palette to navigate.", Toast.LENGTH_SHORT).show();
                    goToScore();
                }
            }
        }
    }

    private void handleNoQuestions() {
        String errorMsg = "No questions found for ID: " + subCategoryId;
        Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
        if (timer != null) timer.cancel();
        finish();
    }

    @Override
    public void onQuestionClicked(int position) {
        loadQuestion(position);
    }

    private void initializeProctoring() {
        cameraExecutor = Executors.newSingleThreadExecutor();
        initFaceDetector();
        initObjectDetector();
        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST_CODE);
        }
    }
    @Override
    protected void onStop() {
        super.onStop();
        if (useCamera && !isFinishing() && !isCheatingDetected) {
            proctoringViolation("App Minimised or Switched.");
        }
    }
    private void initFaceDetector() {
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .setMinFaceSize(0.3f)
                .build();
        faceDetector = FaceDetection.getClient(options);
    }
    private void initObjectDetector() {
        ObjectDetectorOptions options = new ObjectDetectorOptions.Builder()
                .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
                .enableClassification()
                .build();
        objectDetector = ObjectDetection.getClient(options);
    }
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.cameraPreview.getSurfaceProvider());
                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> {
                    @SuppressLint("UnsafeOptInUsageError")
                    android.media.Image mediaImage = imageProxy.getImage();
                    if (mediaImage != null) {
                        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());
                        analyzeFrame(image, imageProxy);
                    }
                });
                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
            } catch (Exception e) {
                Log.e(TAG, "CameraX setup failed", e);
                Toast.makeText(this, "Failed to start camera for proctoring.", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void analyzeFrame(InputImage image, ImageProxy imageProxy) {
        if (isCheatingDetected) {
            imageProxy.close();
            return;
        }

        objectDetector.process(image)
                .addOnSuccessListener(detectedObjects -> {
                    for (DetectedObject obj : detectedObjects) {
                        for (DetectedObject.Label label : obj.getLabels()) {
                            if (label.getText().equals("Mobile phone") || label.getText().equals("Book")) {
                                proctoringViolation("Prohibited object detected: " + label.getText());
                                return;
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Object detection failed", e));

        faceDetector.process(image)
                .addOnSuccessListener(faces -> {
                    if (faces.isEmpty()) {
                        firstMultipleFaceTime = 0;
                        if (noFaceDetectedTime == 0) {
                            noFaceDetectedTime = System.currentTimeMillis();
                        } else if (System.currentTimeMillis() - noFaceDetectedTime > 3000) {
                            proctoringViolation("No face detected.");
                        }
                    } else if (faces.size() > 1) {
                        noFaceDetectedTime = 0;
                        if (firstMultipleFaceTime == 0) {
                            firstMultipleFaceTime = System.currentTimeMillis();
                        } else if (System.currentTimeMillis() - firstMultipleFaceTime > 4000) {
                            proctoringViolation("Multiple people detected.");
                        }
                    } else {
                        noFaceDetectedTime = 0;
                        firstMultipleFaceTime = 0;
                        Face face = faces.get(0);
                        float headEulerAngleY = face.getHeadEulerAngleY();
                        if (Math.abs(headEulerAngleY) > 35) {
                            if (lastLookAwayTime == 0) {
                                lastLookAwayTime = System.currentTimeMillis();
                            } else if (System.currentTimeMillis() - lastLookAwayTime > 3000) {
                                proctoringViolation("User looked away for too long.");
                            }
                        } else {
                            lastLookAwayTime = 0;
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Face detection failed", e))
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private void proctoringViolation(String reason) {
        if (!isCheatingDetected) {
            isCheatingDetected = true;
            violationReason = reason;
            runOnUiThread(() -> {
                Toast.makeText(this, "Cheating Detected: " + reason, Toast.LENGTH_LONG).show();
                goToScore();
            });
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (allPermissionsGranted()) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission is required for this quiz.", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
    private boolean allPermissionsGranted() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
        if (faceDetector != null) faceDetector.close();
        if (objectDetector != null) objectDetector.close();
    }

    private void setStatusBarColor() {
        Window window = getWindow();
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.colorPrimary));
        new WindowInsetsControllerCompat(window, window.getDecorView()).setAppearanceLightStatusBars(true);
    }

    private void goToScore() {
        if (timer != null) timer.cancel();

        // Calculate final score by iterating through the list
        int finalCorrect = 0;
        int finalWrong = 0;

        for (QuestionsModel q : list) {
            if (q.getUserSelectedAnswer() != null) {
                if (q.getUserSelectedAnswer().trim().equalsIgnoreCase(q.getCorrectAnswer().trim())) {
                    finalCorrect++;
                } else {
                    finalWrong++;
                }
            }
        }

        long totalTime = questionTime * 60 * 1000;

        // Save History
        String status = isCheatingDetected ? "Violation: " + violationReason : "Completed";
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        // If cheating, score is 0
        int historyCorrect = isCheatingDetected ? 0 : finalCorrect;
        int historyWrong = isCheatingDetected ? list.size() : finalWrong;

        // Retrieve current logged-in user email
        SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
        String userEmail = prefs.getString("user_email", "guest@example.com");

        dbHelper.insertHistory(new HistoryModel(list.size(), historyCorrect, historyWrong, status, date, categoryName, subCategoryName), userEmail);

        Intent intent = new Intent(QuestionsActivity.this, ScoreActivity.class);
        intent.putExtra("time_taken", totalTime - timeLeft);

        intent.putExtra("cheating_detected", isCheatingDetected);

        if (isCheatingDetected) {
            intent.putExtra("correct", 0);
            intent.putExtra("wrong", list.size());
        } else {
            intent.putExtra("correct", finalCorrect);
            intent.putExtra("wrong", finalWrong);
        }
        intent.putExtra("total_questions", list.size());
        startActivity(intent);
        finish();
    }

    private void startTimer() {
        long time = questionTime * 60 * 1000;
        timer = new CountDownTimer(time + 1000, 1000) {
            @Override
            public void onTick(long l) {
                timeLeft = l;
                String remainingTime = String.format("%02d:%02d min", TimeUnit.MILLISECONDS.toMinutes(l), TimeUnit.MILLISECONDS.toSeconds(l) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(l)));
                binding.timerText.setText(remainingTime);
            }
            @Override
            public void onFinish() {
                goToScore();
            }
        };
    }

    private void enableOption(boolean enable) {
        for (int i = 0; i < binding.optionContainer.getChildCount(); i++) {
            View child = binding.optionContainer.getChildAt(i);
            if (child instanceof RadioButton) {
                child.setEnabled(enable);
                if (enable) {
                    child.setBackgroundResource(R.drawable.btn_option_bg);
                    ((RadioButton) child).setTextColor(Color.BLACK);
                    ((RadioButton) child).setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                }
            }
        }
    }

    private void playAnimation(View view, int value, final String data) {
        view.animate().alpha(value).scaleX(value).scaleY(value).setDuration(500).setStartDelay(100)
                .setInterpolator(new DecelerateInterpolator()).setListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(@NonNull Animator animation) {
                        if (value == 0 && count < 4) {
                            String option = "";
                            if (count == 0) option = list.get(position).getOptionA();
                            else if (count == 1) option = list.get(position).getOptionB();
                            else if (count == 2) option = list.get(position).getOptionC();
                            else if (count == 3) option = list.get(position).getOptionD();

                            View child = binding.optionContainer.getChildAt(count);
                            playAnimation(child, 0, option);
                            count++;
                        }
                    }
                    @Override
                    public void onAnimationEnd(@NonNull Animator animation) {
                        if (value == 0) {
                            if (view instanceof TextView) {
                                ((TextView) view).setText(data);
                                if(view.getId() == R.id.question) {
                                    binding.questionCount.setText((position + 1) + "/" + list.size());
                                }
                            } else if (view instanceof RadioButton) {
                                ((RadioButton) view).setText(data);
                                ((RadioButton) view).setTextColor(Color.BLACK);
                            }
                            view.setTag(data);
                            playAnimation(view, 1, data);
                        } else {
                            // When appear animation ends for the last item, restore selection
                            if (view instanceof RadioButton && count >= 4) {
                                restoreUserSelection(list.get(position));
                            }
                        }
                    }
                    @Override public void onAnimationCancel(@NonNull Animator animation) {}
                    @Override public void onAnimationRepeat(@NonNull Animator animation) {}
                });
    }

    private void selectOption(RadioButton selectedOption) {
        for (int i = 0; i < binding.optionContainer.getChildCount(); i++) {
            View child = binding.optionContainer.getChildAt(i);
            if (child instanceof RadioButton) {
                child.setBackgroundResource(R.drawable.btn_option_bg);
                ((RadioButton) child).setTextColor(Color.BLACK);
                ((RadioButton) child).setButtonTintList(ColorStateList.valueOf(Color.BLACK));
            }
        }

        selectedOption.setBackgroundResource(R.drawable.btn_rounded);
        selectedOption.setTextColor(Color.WHITE);
        selectedOption.setButtonTintList(ColorStateList.valueOf(Color.WHITE));

        currentSelectedOption = selectedOption;

        // REMOVED: Auto-advance logic.
        // list.get(position).setUserSelectedAnswer(...) is now only done when user clicks Submit.
    }

    private void submitAnswer() {
        // CHANGED: Restore logic to disable options and require Next click
        // enableOption(false); // Optional: if we want to lock it.
        paletteAdapter.setQuestionState(position, 1);
        isCurrentQuestionAnswered = true;
        binding.btnNext.setText("Next Question");

        // Save the selected answer to the model
        list.get(position).setUserSelectedAnswer(currentSelectedOption.getText().toString());
    }
}
