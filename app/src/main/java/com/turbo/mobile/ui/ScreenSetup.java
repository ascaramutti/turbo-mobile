package com.turbo.mobile.ui;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.turbo.mobile.AppContainer;
import com.turbo.mobile.R;
import com.turbo.mobile.TurboApp;
import com.turbo.mobile.ui.auth.AuthViewModel;

import java.util.Calendar;

public class ScreenSetup {

    private static final SystemBarStyle DARK_ICONS = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT);

    public static void fitSystemBars(AppCompatActivity activity, View root) {
        EdgeToEdge.enable(activity, DARK_ICONS, DARK_ICONS);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets barsAndKeyboard = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(barsAndKeyboard.left, barsAndKeyboard.top, barsAndKeyboard.right, barsAndKeyboard.bottom);
            return insets;
        });
    }

    public static void showInitials(AppCompatActivity activity, TextView avatar) {
        AppContainer container = ((TurboApp) activity.getApplication()).getContainer();
        AuthViewModel viewModel = new AuthViewModel(container.userRepository, container.sessionManager);
        avatar.setText(viewModel.getInitials());
    }

    public static void fillSpinner(Spinner spinner, String[] options) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(spinner.getContext(), R.layout.item_filter_option, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    public interface DayPickedListener {
        void onDayPicked(long day);
    }

    public static void showDatePicker(Context context, long selectedDay, long firstDay, long lastDay, DayPickedListener listener) {
        Calendar selected = Calendar.getInstance();
        selected.setTimeInMillis(selectedDay);
        DatePickerDialog dialog = new DatePickerDialog(
                context,
                (picker, year, month, dayOfMonth) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.clear();
                    picked.set(year, month, dayOfMonth);
                    listener.onDayPicked(picked.getTimeInMillis());
                },
                selected.get(Calendar.YEAR),
                selected.get(Calendar.MONTH),
                selected.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(firstDay);
        dialog.getDatePicker().setMaxDate(lastDay);
        dialog.show();
    }
}
