package com.jagasehat.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "jaga_sehat_prefs";
    private static final String KEY_PROFILE = "profile";
    private static final String KEY_MEALS = "meals";
    private static final String KEY_DRINKS = "drinks";
    private static final String KEY_EXERCISES = "exercises";
    private static final String KEY_POSTS = "posts";
    private static final String KEY_PROGRAM = "program";
    private static final String KEY_WATER_TIME = "water_time";
    private static final String KEY_EXERCISE_TIME = "exercise_time";
    private static final String KEY_SNACK_TIME = "snack_time";
    private static final String KEY_SOCIAL_ACTIONS = "social_actions";
    private static final String KEY_FRIENDS = "friends";
    private static final String KEY_POINTS = "points";
    private static final String KEY_LAST_CHECKIN_DAY = "last_checkin_day";

    private final DecimalFormat decimalFormat = new DecimalFormat("#0.0");

    private SharedPreferences preferences;

    private LinearLayout sectionDashboard;
    private LinearLayout sectionProfile;
    private LinearLayout sectionMeals;
    private LinearLayout sectionDrinks;
    private LinearLayout sectionExercise;
    private LinearLayout sectionCommunity;
    private LinearLayout communityFeedContainer;

    private TextView tvWelcome;
    private TextView tvAccountSummary;
    private TextView tvTodayIntake;
    private TextView tvTodayBurn;
    private TextView tvBalance;
    private TextView tvPointsSummary;
    private TextView tvGoalSummary;
    private TextView tvReminderSummary;
    private TextView tvBadges;
    private TextView tvProfileStatus;
    private TextView tvMealHistory;
    private TextView tvDrinkHistory;
    private TextView tvExerciseHistory;
    private TextView tvFriendsList;

    private EditText etName;
    private EditText etGender;
    private EditText etHeight;
    private EditText etWeight;
    private EditText etDob;
    private EditText etMealName;
    private EditText etMealCalories;
    private EditText etDrinkName;
    private EditText etDrinkCalories;
    private EditText etExerciseName;
    private EditText etExerciseDuration;
    private EditText etExerciseCalories;
    private EditText etFriendName;

    private CheckBox cbMealShare;
    private CheckBox cbDrinkShare;
    private CheckBox cbExerciseShare;

    private Spinner spinnerProgram;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);

        bindViews();
        seedInitialPosts();
        seedInitialFriends();
        setupProgramSpinner();
        setupActions();
        requestNotificationPermissionIfNeeded();
        loadProfileIntoForm();
        renderAll();

        String openSection = getIntent().getStringExtra("open_section");
        if ("dashboard".equals(openSection)) {
            showSection(sectionDashboard);
        }
    }

    private void bindViews() {
        sectionDashboard = findViewById(R.id.sectionDashboard);
        sectionProfile = findViewById(R.id.sectionProfile);
        sectionMeals = findViewById(R.id.sectionMeals);
        sectionDrinks = findViewById(R.id.sectionDrinks);
        sectionExercise = findViewById(R.id.sectionExercise);
        sectionCommunity = findViewById(R.id.sectionCommunity);
        communityFeedContainer = findViewById(R.id.communityFeedContainer);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvAccountSummary = findViewById(R.id.tvAccountSummary);
        tvTodayIntake = findViewById(R.id.tvTodayIntake);
        tvTodayBurn = findViewById(R.id.tvTodayBurn);
        tvBalance = findViewById(R.id.tvBalance);
        tvPointsSummary = findViewById(R.id.tvPointsSummary);
        tvGoalSummary = findViewById(R.id.tvGoalSummary);
        tvReminderSummary = findViewById(R.id.tvReminderSummary);
        tvBadges = findViewById(R.id.tvBadges);
        tvProfileStatus = findViewById(R.id.tvProfileStatus);
        tvMealHistory = findViewById(R.id.tvMealHistory);
        tvDrinkHistory = findViewById(R.id.tvDrinkHistory);
        tvExerciseHistory = findViewById(R.id.tvExerciseHistory);
        tvFriendsList = findViewById(R.id.tvFriendsList);

        etName = findViewById(R.id.etName);
        etGender = findViewById(R.id.etGender);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etDob = findViewById(R.id.etDob);
        etMealName = findViewById(R.id.etMealName);
        etMealCalories = findViewById(R.id.etMealCalories);
        etDrinkName = findViewById(R.id.etDrinkName);
        etDrinkCalories = findViewById(R.id.etDrinkCalories);
        etExerciseName = findViewById(R.id.etExerciseName);
        etExerciseDuration = findViewById(R.id.etExerciseDuration);
        etExerciseCalories = findViewById(R.id.etExerciseCalories);
        etFriendName = findViewById(R.id.etFriendName);

        cbMealShare = findViewById(R.id.cbMealShare);
        cbDrinkShare = findViewById(R.id.cbDrinkShare);
        cbExerciseShare = findViewById(R.id.cbExerciseShare);

        spinnerProgram = findViewById(R.id.spinnerProgram);
    }

    private void setupActions() {
        findViewById(R.id.btnNavDashboard).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSection(sectionDashboard);
            }
        });
        findViewById(R.id.btnNavProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSection(sectionProfile);
            }
        });
        findViewById(R.id.btnNavMeals).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSection(sectionMeals);
            }
        });
        findViewById(R.id.btnNavDrinks).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSection(sectionDrinks);
            }
        });
        findViewById(R.id.btnNavExercise).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSection(sectionExercise);
            }
        });
        findViewById(R.id.btnNavCommunity).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSection(sectionCommunity);
            }
        });

        findViewById(R.id.btnSaveProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
            }
        });
        findViewById(R.id.btnAddMeal).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addMeal();
            }
        });
        findViewById(R.id.btnAddDrink).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addDrink();
            }
        });
        findViewById(R.id.btnAddExercise).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addExercise();
            }
        });
        findViewById(R.id.btnSaveProgram).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProgram();
            }
        });
        findViewById(R.id.btnPickWaterTime).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePicker("water");
            }
        });
        findViewById(R.id.btnPickExerciseTime).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePicker("exercise");
            }
        });
        findViewById(R.id.btnPickSnackTime).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePicker("snack");
            }
        });
        findViewById(R.id.btnCompleteWater).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                completeHabit("water", 5, "menyelesaikan pengingat air putih");
            }
        });
        findViewById(R.id.btnCompleteSnack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                completeHabit("snack", 5, "menyelesaikan camilan sehat");
            }
        });
        findViewById(R.id.btnCompleteExerciseHabit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                completeHabit("exercise", 10, "menyelesaikan olahraga harian");
            }
        });
        findViewById(R.id.btnAddFriend).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addFriend();
            }
        });
    }

    private void setupProgramSpinner() {
        ArrayList<String> programs = new ArrayList<String>();
        programs.add("Maintain Healthy Balance");
        programs.add("Weight Loss");
        programs.add("Improve Muscle");
        programs.add("More Daily Energy");
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                programs
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProgram.setAdapter(adapter);

        String selectedProgram = preferences.getString(KEY_PROGRAM, "Maintain Healthy Balance");
        int position = programs.indexOf(selectedProgram);
        if (position >= 0) {
            spinnerProgram.setSelection(position);
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2001);
            }
        }
    }

    private void showSection(LinearLayout selectedSection) {
        sectionDashboard.setVisibility(View.GONE);
        sectionProfile.setVisibility(View.GONE);
        sectionMeals.setVisibility(View.GONE);
        sectionDrinks.setVisibility(View.GONE);
        sectionExercise.setVisibility(View.GONE);
        sectionCommunity.setVisibility(View.GONE);
        selectedSection.setVisibility(View.VISIBLE);
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String gender = etGender.getText().toString().trim();
        String heightText = etHeight.getText().toString().trim();
        String weightText = etWeight.getText().toString().trim();
        String dob = etDob.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(gender)
                || TextUtils.isEmpty(heightText) || TextUtils.isEmpty(weightText)
                || TextUtils.isEmpty(dob)) {
            toast("Lengkapi semua field profil terlebih dahulu.");
            return;
        }

        double height;
        double weight;
        try {
            height = Double.parseDouble(heightText);
            weight = Double.parseDouble(weightText);
        } catch (NumberFormatException ex) {
            toast("Tinggi dan berat badan harus berupa angka.");
            return;
        }

        if (height <= 0 || weight <= 0) {
            toast("Tinggi dan berat badan harus lebih besar dari 0.");
            return;
        }

        JSONObject profile = new JSONObject();
        try {
            profile.put("name", name);
            profile.put("gender", gender);
            profile.put("height", height);
            profile.put("weight", weight);
            profile.put("dob", dob);
            profile.put("bmi", calculateBmi(height, weight));
        } catch (JSONException e) {
            toast("Gagal menyimpan profil.");
            return;
        }

        preferences.edit().putString(KEY_PROFILE, profile.toString()).apply();
        awardPoints(10);
        toast("Profil kesehatan tersimpan.");
        renderAll();
    }

    private void addMeal() {
        String name = etMealName.getText().toString().trim();
        String caloriesText = etMealCalories.getText().toString().trim();
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(caloriesText)) {
            toast("Isi nama makanan dan kalori terlebih dahulu.");
            return;
        }
        int calories;
        try {
            calories = Integer.parseInt(caloriesText);
        } catch (NumberFormatException ex) {
            toast("Kalori makanan harus berupa angka.");
            return;
        }
        if (calories <= 0) {
            toast("Kalori makanan harus lebih besar dari 0.");
            return;
        }

        JSONArray meals = getArray(KEY_MEALS);
        JSONObject meal = new JSONObject();
        try {
            meal.put("id", System.currentTimeMillis());
            meal.put("name", name);
            meal.put("calories", calories);
            meal.put("shared", cbMealShare.isChecked());
            meals.put(meal);
            saveArray(KEY_MEALS, meals);
            awardPoints(4);
            if (cbMealShare.isChecked()) {
                addPost("You", "Meal", name + " (" + calories + " kcal)");
            }
        } catch (JSONException e) {
            toast("Gagal menambah makanan.");
            return;
        }

        etMealName.setText("");
        etMealCalories.setText("");
        cbMealShare.setChecked(false);
        toast("Makanan berhasil ditambahkan.");
        renderAll();
    }

    private void addDrink() {
        String name = etDrinkName.getText().toString().trim();
        String caloriesText = etDrinkCalories.getText().toString().trim();
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(caloriesText)) {
            toast("Isi nama minuman dan kalori terlebih dahulu.");
            return;
        }
        int calories;
        try {
            calories = Integer.parseInt(caloriesText);
        } catch (NumberFormatException ex) {
            toast("Kalori minuman harus berupa angka.");
            return;
        }
        if (calories < 0) {
            toast("Kalori minuman tidak boleh negatif.");
            return;
        }

        JSONArray drinks = getArray(KEY_DRINKS);
        JSONObject drink = new JSONObject();
        try {
            drink.put("id", System.currentTimeMillis());
            drink.put("name", name);
            drink.put("calories", calories);
            drink.put("shared", cbDrinkShare.isChecked());
            drinks.put(drink);
            saveArray(KEY_DRINKS, drinks);
            awardPoints(3);
            if (cbDrinkShare.isChecked()) {
                addPost("You", "Drink", name + " (" + calories + " kcal)");
            }
        } catch (JSONException e) {
            toast("Gagal menambah minuman.");
            return;
        }

        etDrinkName.setText("");
        etDrinkCalories.setText("");
        cbDrinkShare.setChecked(false);
        toast("Minuman berhasil ditambahkan.");
        renderAll();
    }

    private void addExercise() {
        String name = etExerciseName.getText().toString().trim();
        String durationText = etExerciseDuration.getText().toString().trim();
        String caloriesText = etExerciseCalories.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(durationText) || TextUtils.isEmpty(caloriesText)) {
            toast("Lengkapi nama olahraga, durasi, dan kalori terbakar.");
            return;
        }

        int duration;
        int calories;
        try {
            duration = Integer.parseInt(durationText);
            calories = Integer.parseInt(caloriesText);
        } catch (NumberFormatException ex) {
            toast("Durasi dan kalori olahraga harus berupa angka.");
            return;
        }

        if (duration <= 0 || calories <= 0) {
            toast("Durasi dan kalori terbakar harus lebih besar dari 0.");
            return;
        }

        JSONArray exercises = getArray(KEY_EXERCISES);
        JSONObject exercise = new JSONObject();
        try {
            exercise.put("id", System.currentTimeMillis());
            exercise.put("name", name);
            exercise.put("duration", duration);
            exercise.put("calories", calories);
            exercise.put("shared", cbExerciseShare.isChecked());
            exercises.put(exercise);
            saveArray(KEY_EXERCISES, exercises);
            awardPoints(8);
            if (cbExerciseShare.isChecked()) {
                addPost("You", "Exercise", name + " selama " + duration + " menit (" + calories + " kcal)");
            }
        } catch (JSONException e) {
            toast("Gagal menambah olahraga.");
            return;
        }

        etExerciseName.setText("");
        etExerciseDuration.setText("");
        etExerciseCalories.setText("");
        cbExerciseShare.setChecked(false);
        toast("Olahraga berhasil ditambahkan.");
        renderAll();
    }

    private void saveProgram() {
        String program = String.valueOf(spinnerProgram.getSelectedItem());
        preferences.edit().putString(KEY_PROGRAM, program).apply();
        toast("Program kesehatan aktif: " + program);
        renderAll();
    }

    private void addFriend() {
        String friendName = etFriendName.getText().toString().trim();
        if (TextUtils.isEmpty(friendName)) {
            toast("Masukkan nama teman terlebih dahulu.");
            return;
        }

        JSONArray friends = getArray(KEY_FRIENDS);
        for (int i = 0; i < friends.length(); i++) {
            if (friendName.equalsIgnoreCase(friends.optString(i))) {
                toast("Teman ini sudah ada di daftar.");
                return;
            }
        }
        friends.put(friendName);
        saveArray(KEY_FRIENDS, friends);
        incrementSocialActions();
        awardPoints(3);
        addPost(friendName, "Friend", "Baru terhubung dan siap saling menyemangati.");
        etFriendName.setText("");
        toast("Teman berhasil ditambahkan.");
        renderAll();
    }

    private void completeHabit(String type, int points, String postContent) {
        awardPoints(points);
        preferences.edit().putString(KEY_LAST_CHECKIN_DAY, currentDayToken()).apply();
        addPost("You", "Habit", "Baru saja " + postContent + ".");
        toast("Habit tercatat. +" + points + " poin.");
        renderAll();
    }

    private void openTimePicker(final String type) {
        Calendar calendar = Calendar.getInstance();
        String stored = preferences.getString(getReminderKey(type), "");
        if (!TextUtils.isEmpty(stored) && stored.contains(":")) {
            String[] parts = stored.split(":");
            if (parts.length == 2) {
                calendar.set(Calendar.HOUR_OF_DAY, parseInt(parts[0], calendar.get(Calendar.HOUR_OF_DAY)));
                calendar.set(Calendar.MINUTE, parseInt(parts[1], calendar.get(Calendar.MINUTE)));
            }
        }

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(android.widget.TimePicker view, int hourOfDay, int minute) {
                        String value = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                        preferences.edit().putString(getReminderKey(type), value).apply();
                        scheduleReminder(type, hourOfDay, minute);
                        toast("Pengingat " + getReminderLabel(type) + " diatur pada " + value);
                        renderAll();
                    }
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private void scheduleReminder(String type, int hourOfDay, int minute) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("type", type);
        int requestCode = "water".equals(type) ? 1101 : ("exercise".equals(type) ? 1102 : 1103);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
        );
    }

    private void renderAll() {
        renderDashboard();
        renderProfileStatus();
        renderHistory(KEY_MEALS, tvMealHistory, "Belum ada makanan tercatat.", " kcal");
        renderHistory(KEY_DRINKS, tvDrinkHistory, "Belum ada minuman tercatat.", " kcal");
        renderExerciseHistory();
        renderFriendsList();
        renderCommunityFeed();
    }

    private void renderDashboard() {
        JSONObject profile = getProfile();
        String name = profile.optString("name", "Teman Sehat");
        tvWelcome.setText("Halo, " + name + ". Jaga ritme sehatmu hari ini.");
        tvAccountSummary.setText("Profil " + (profile.length() == 0 ? "belum lengkap" : "aktif")
                + " • Teman terhubung: " + getArray(KEY_FRIENDS).length());

        int intake = sumCalories(getArray(KEY_MEALS)) + sumCalories(getArray(KEY_DRINKS));
        int burned = sumCalories(getArray(KEY_EXERCISES));
        int balance = intake - burned;

        tvTodayIntake.setText("Kalori masuk: " + intake + " kcal");
        tvTodayBurn.setText("Kalori keluar: " + burned + " kcal");
        if (balance > 0) {
            tvBalance.setText("Status: surplus " + balance + " kcal");
        } else if (balance < 0) {
            tvBalance.setText("Status: defisit " + Math.abs(balance) + " kcal");
        } else {
            tvBalance.setText("Status: seimbang");
        }

        tvPointsSummary.setText("Poin: " + preferences.getInt(KEY_POINTS, 0)
                + " • Streak: " + calculateStreak() + " hari");

        String program = preferences.getString(KEY_PROGRAM, "Maintain Healthy Balance");
        double bmi = profile.optDouble("bmi", 0);
        String bmiText = bmi > 0 ? decimalFormat.format(bmi) : "-";
        tvGoalSummary.setText("Program aktif: " + program + "\nBMI saat ini: " + bmiText);

        String waterTime = preferences.getString(KEY_WATER_TIME, "belum diatur");
        String exerciseTime = preferences.getString(KEY_EXERCISE_TIME, "belum diatur");
        String snackTime = preferences.getString(KEY_SNACK_TIME, "belum diatur");
        tvReminderSummary.setText("Pengingat air putih: " + waterTime
                + "\nPengingat olahraga: " + exerciseTime
                + "\nPengingat camilan sehat: " + snackTime);

        tvBadges.setText(buildBadgeSummary());
    }

    private void renderProfileStatus() {
        JSONObject profile = getProfile();
        if (profile.length() == 0) {
            tvProfileStatus.setText("Lengkapi profil untuk mendapatkan BMI dan personalisasi program.");
            return;
        }

        StringBuilder builder = new StringBuilder();
        builder.append("Nama: ").append(profile.optString("name")).append("\n");
        builder.append("Gender: ").append(profile.optString("gender")).append("\n");
        builder.append("Tinggi/berat: ")
                .append(profile.optDouble("height"))
                .append(" cm / ")
                .append(profile.optDouble("weight"))
                .append(" kg\n");
        builder.append("Tanggal lahir: ").append(profile.optString("dob")).append("\n");
        builder.append("BMI: ").append(decimalFormat.format(profile.optDouble("bmi", 0)));
        tvProfileStatus.setText(builder.toString());
    }

    private void renderHistory(String key, TextView target, String emptyText, String suffix) {
        JSONArray array = getArray(key);
        if (array.length() == 0) {
            target.setText(emptyText);
            return;
        }

        StringBuilder builder = new StringBuilder();
        for (int i = array.length() - 1; i >= 0; i--) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) {
                continue;
            }
            builder.append("* ")
                    .append(item.optString("name"))
                    .append(" - ")
                    .append(item.optInt("calories"))
                    .append(suffix);
            if (item.optBoolean("shared")) {
                builder.append(" * dibagikan");
            }
            builder.append("\n");
        }
        target.setText(builder.toString().trim());
    }

    private void renderExerciseHistory() {
        JSONArray array = getArray(KEY_EXERCISES);
        if (array.length() == 0) {
            tvExerciseHistory.setText("Belum ada olahraga tercatat.");
            return;
        }

        StringBuilder builder = new StringBuilder();
        for (int i = array.length() - 1; i >= 0; i--) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) {
                continue;
            }
            builder.append("* ")
                    .append(item.optString("name"))
                    .append(" - ")
                    .append(item.optInt("duration"))
                    .append(" menit - ")
                    .append(item.optInt("calories"))
                    .append(" kcal");
            if (item.optBoolean("shared")) {
                builder.append(" * dibagikan");
            }
            builder.append("\n");
        }
        tvExerciseHistory.setText(builder.toString().trim());
    }

    private void renderFriendsList() {
        JSONArray friends = getArray(KEY_FRIENDS);
        if (friends.length() == 0) {
            tvFriendsList.setText("Belum ada teman yang terhubung.");
            return;
        }

        StringBuilder builder = new StringBuilder("Teman terhubung:\n");
        for (int i = 0; i < friends.length(); i++) {
            builder.append("* ").append(friends.optString(i)).append("\n");
        }
        tvFriendsList.setText(builder.toString().trim());
    }

    private void renderCommunityFeed() {
        communityFeedContainer.removeAllViews();
        JSONArray posts = getArray(KEY_POSTS);
        if (posts.length() == 0) {
            TextView empty = new TextView(this);
            empty.setText("Belum ada aktivitas komunitas.");
            communityFeedContainer.addView(empty);
            return;
        }

        for (int i = posts.length() - 1; i >= 0; i--) {
            JSONObject post = posts.optJSONObject(i);
            if (post == null) {
                continue;
            }
            communityFeedContainer.addView(createPostCard(post, i));
        }
    }

    private View createPostCard(final JSONObject post, final int index) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 24, 24, 24);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.bottomMargin = 16;
        card.setLayoutParams(cardParams);
        card.setBackgroundResource(R.drawable.section_background);

        TextView author = new TextView(this);
        author.setText(post.optString("author") + " * " + post.optString("type"));
        author.setTextSize(16);
        author.setTextColor(getColorSafe(R.color.textPrimary));
        author.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(author);

        TextView content = new TextView(this);
        content.setText(post.optString("content"));
        content.setTextSize(15);
        content.setTextColor(getColorSafe(R.color.textSecondary));
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        contentParams.topMargin = 10;
        content.setLayoutParams(contentParams);
        card.addView(content);

        final TextView social = new TextView(this);
        social.setText(buildSocialLine(post));
        social.setTextSize(14);
        LinearLayout.LayoutParams socialParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        socialParams.topMargin = 10;
        social.setLayoutParams(socialParams);
        card.addView(social);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        actionParams.topMargin = 12;
        actions.setLayoutParams(actionParams);

        Button likeButton = new Button(this);
        likeButton.setText("Like");
        likeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                likePost(index);
            }
        });
        actions.addView(likeButton);

        Button commentButton = new Button(this);
        commentButton.setText("Komentar");
        LinearLayout.LayoutParams commentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        commentParams.leftMargin = 12;
        commentButton.setLayoutParams(commentParams);
        commentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                commentOnPost(index);
            }
        });
        actions.addView(commentButton);

        card.addView(actions);

        TextView comments = new TextView(this);
        comments.setText(buildCommentsPreview(post));
        comments.setTextSize(13);
        comments.setTextColor(getColorSafe(R.color.textSecondary));
        LinearLayout.LayoutParams commentPreviewParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        commentPreviewParams.topMargin = 10;
        comments.setLayoutParams(commentPreviewParams);
        card.addView(comments);

        return card;
    }

    private void likePost(int index) {
        JSONArray posts = getArray(KEY_POSTS);
        JSONObject post = posts.optJSONObject(index);
        if (post == null) {
            return;
        }
        try {
            post.put("likes", post.optInt("likes") + 1);
            posts.put(index, post);
            saveArray(KEY_POSTS, posts);
            incrementSocialActions();
            awardPoints(1);
            renderAll();
        } catch (JSONException e) {
            toast("Gagal memberi like.");
        }
    }

    private void commentOnPost(final int index) {
        final EditText input = new EditText(this);
        input.setHint("Tulis komentar singkat");
        new AlertDialog.Builder(this)
                .setTitle("Tambahkan komentar")
                .setView(input)
                .setPositiveButton("Kirim", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        String value = input.getText().toString().trim();
                        if (TextUtils.isEmpty(value)) {
                            toast("Komentar tidak boleh kosong.");
                            return;
                        }
                        JSONArray posts = getArray(KEY_POSTS);
                        JSONObject post = posts.optJSONObject(index);
                        if (post == null) {
                            return;
                        }
                        JSONArray comments = post.optJSONArray("comments");
                        if (comments == null) {
                            comments = new JSONArray();
                        }
                        comments.put("You: " + value);
                        try {
                            post.put("comments", comments);
                            posts.put(index, post);
                            saveArray(KEY_POSTS, posts);
                            incrementSocialActions();
                            awardPoints(2);
                            renderAll();
                        } catch (JSONException e) {
                            toast("Gagal menyimpan komentar.");
                        }
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void addPost(String author, String type, String content) {
        JSONArray posts = getArray(KEY_POSTS);
        JSONObject post = new JSONObject();
        try {
            post.put("author", author);
            post.put("type", type);
            post.put("content", content);
            post.put("likes", 0);
            post.put("comments", new JSONArray());
            posts.put(post);
            saveArray(KEY_POSTS, posts);
        } catch (JSONException e) {
            toast("Gagal membagikan ke komunitas.");
        }
    }

    private void seedInitialPosts() {
        JSONArray posts = getArray(KEY_POSTS);
        if (posts.length() > 0) {
            return;
        }

        try {
            posts.put(createSeedPost("Nadia", "Meal", "Salad bowl 320 kcal sebelum meeting pagi."));
            posts.put(createSeedPost("Rafi", "Exercise", "Jogging 25 menit untuk jaga energi kerja."));
            posts.put(createSeedPost("Mira", "Drink", "Infused water tanpa gula biar hidrasi tetap jalan."));
            saveArray(KEY_POSTS, posts);
        } catch (JSONException e) {
            toast("Gagal menyiapkan feed awal.");
        }
    }

    private void seedInitialFriends() {
        JSONArray friends = getArray(KEY_FRIENDS);
        if (friends.length() > 0) {
            return;
        }
        friends.put("Nadia");
        friends.put("Rafi");
        friends.put("Mira");
        saveArray(KEY_FRIENDS, friends);
    }

    private JSONObject createSeedPost(String author, String type, String content) throws JSONException {
        JSONObject post = new JSONObject();
        post.put("author", author);
        post.put("type", type);
        post.put("content", content);
        post.put("likes", 1);
        JSONArray comments = new JSONArray();
        comments.put("Coach: Tetap konsisten ya.");
        post.put("comments", comments);
        return post;
    }

    private String buildSocialLine(JSONObject post) {
        JSONArray comments = post.optJSONArray("comments");
        int commentCount = comments == null ? 0 : comments.length();
        return "Likes: " + post.optInt("likes") + " * Komentar: " + commentCount;
    }

    private String buildCommentsPreview(JSONObject post) {
        JSONArray comments = post.optJSONArray("comments");
        if (comments == null || comments.length() == 0) {
            return "Belum ada komentar.";
        }
        StringBuilder builder = new StringBuilder("Komentar terbaru:\n");
        int start = Math.max(0, comments.length() - 2);
        for (int i = start; i < comments.length(); i++) {
            builder.append("* ").append(comments.optString(i)).append("\n");
        }
        return builder.toString().trim();
    }

    private String buildBadgeSummary() {
        ArrayList<String> badges = new ArrayList<String>();
        JSONObject profile = getProfile();
        if (profile.length() > 0) {
            badges.add("Fresh Start");
        }
        if (getArray(KEY_MEALS).length() >= 3) {
            badges.add("Meal Tracker");
        }
        if (getArray(KEY_DRINKS).length() >= 3) {
            badges.add("Hydration Hero");
        }
        if (getArray(KEY_EXERCISES).length() >= 3) {
            badges.add("Move Maker");
        }
        if (preferences.getInt(KEY_SOCIAL_ACTIONS, 0) >= 3) {
            badges.add("Social Spark");
        }
        if (preferences.getInt(KEY_POINTS, 0) >= 20) {
            badges.add("Consistency Booster");
        }
        if (getArray(KEY_FRIENDS).length() >= 3) {
            badges.add("Circle Builder");
        }

        if (badges.isEmpty()) {
            return "Badge aktif: mulai isi profil dan log aktivitas untuk membuka badge pertama.";
        }

        StringBuilder builder = new StringBuilder("Badge aktif: ");
        for (int i = 0; i < badges.size(); i++) {
            if (i > 0) {
                builder.append(" * ");
            }
            builder.append(badges.get(i));
        }
        return builder.toString();
    }

    private void incrementSocialActions() {
        int current = preferences.getInt(KEY_SOCIAL_ACTIONS, 0);
        preferences.edit().putInt(KEY_SOCIAL_ACTIONS, current + 1).apply();
    }

    private void loadProfileIntoForm() {
        JSONObject profile = getProfile();
        etName.setText(profile.optString("name", ""));
        etGender.setText(profile.optString("gender", ""));
        double height = profile.optDouble("height", 0);
        double weight = profile.optDouble("weight", 0);
        etHeight.setText(height > 0 ? stripTrailingZero(height) : "");
        etWeight.setText(weight > 0 ? stripTrailingZero(weight) : "");
        etDob.setText(profile.optString("dob", ""));
    }

    private JSONObject getProfile() {
        String raw = preferences.getString(KEY_PROFILE, "");
        if (TextUtils.isEmpty(raw)) {
            return new JSONObject();
        }
        try {
            return new JSONObject(raw);
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    private JSONArray getArray(String key) {
        String raw = preferences.getString(key, "");
        if (TextUtils.isEmpty(raw)) {
            return new JSONArray();
        }
        try {
            return new JSONArray(raw);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private void saveArray(String key, JSONArray array) {
        preferences.edit().putString(key, array.toString()).apply();
    }

    private int sumCalories(JSONArray array) {
        int total = 0;
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item != null) {
                total += item.optInt("calories");
            }
        }
        return total;
    }

    private void awardPoints(int points) {
        int current = preferences.getInt(KEY_POINTS, 0);
        preferences.edit().putInt(KEY_POINTS, current + points).apply();
    }

    private String getReminderKey(String type) {
        if ("water".equals(type)) {
            return KEY_WATER_TIME;
        }
        if ("exercise".equals(type)) {
            return KEY_EXERCISE_TIME;
        }
        return KEY_SNACK_TIME;
    }

    private String getReminderLabel(String type) {
        if ("water".equals(type)) {
            return "air putih";
        }
        if ("exercise".equals(type)) {
            return "olahraga";
        }
        return "camilan sehat";
    }

    private int calculateStreak() {
        String lastDay = preferences.getString(KEY_LAST_CHECKIN_DAY, "");
        return currentDayToken().equals(lastDay) ? 1 : 0;
    }

    private String currentDayToken() {
        Calendar calendar = Calendar.getInstance();
        return String.format(
                Locale.getDefault(),
                "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
        );
    }

    private double calculateBmi(double heightCm, double weightKg) {
        double heightM = heightCm / 100d;
        return weightKg / (heightM * heightM);
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private String stripTrailingZero(double value) {
        if (value == (long) value) {
            return String.format(Locale.getDefault(), "%d", (long) value);
        }
        return String.format(Locale.getDefault(), "%.1f", value);
    }

    private int getColorSafe(int colorRes) {
        if (Build.VERSION.SDK_INT >= 23) {
            return getColor(colorRes);
        }
        return getResources().getColor(colorRes);
    }

    private void toast(String message) {
        Toast toast = Toast.makeText(this, message, Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.BOTTOM, 0, 120);
        toast.show();
    }
}
