package com.AryanMathur.texteditorassignment;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ToggleButton;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private Button buttonAddText, buttonIncreaseSize, buttonDecreaseSize, buttonUndo, buttonRedo;
    private ToggleButton toggleBold, toggleItalic, toggleUnderline;
    private Spinner spinnerFont;
    private FrameLayout canvasContainer;
    private TextView textViewFontSize;

    private EditText currentlySelectedView = null;
    private Deque<ViewState> undoStack = new ArrayDeque<>();
    private Deque<ViewState> redoStack = new ArrayDeque<>();
    private float dX, dY;
    private float lastTouchX, lastTouchY;
    private boolean isUndoingOrRedoing = false;
    private static final int CLICK_ACTION_THRESHOLD = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        canvasContainer = findViewById(R.id.canvas_container);
        buttonAddText = findViewById(R.id.button_add_text);
        buttonIncreaseSize = findViewById(R.id.button_increase_size);
        buttonDecreaseSize = findViewById(R.id.button_decrease_size);
        toggleBold = findViewById(R.id.toggle_bold);
        toggleItalic = findViewById(R.id.toggle_italic);
        toggleUnderline = findViewById(R.id.toggle_underline);
        spinnerFont = findViewById(R.id.spinner_font);
        buttonUndo = findViewById(R.id.button_undo);
        buttonRedo = findViewById(R.id.button_redo);
        textViewFontSize = findViewById(R.id.text_view_font_size);

        buttonAddText.setOnClickListener(v -> showAddTextDialog());
        buttonIncreaseSize.setOnClickListener(v -> changeTextSize(2));
        buttonDecreaseSize.setOnClickListener(v -> changeTextSize(-2));
        toggleBold.setOnCheckedChangeListener((buttonView, isChecked) -> updateTextStyle());
        toggleItalic.setOnCheckedChangeListener((buttonView, isChecked) -> updateTextStyle());
        toggleUnderline.setOnCheckedChangeListener((buttonView, isChecked) -> updateTextStyle());
        buttonUndo.setOnClickListener(v -> undo());
        buttonRedo.setOnClickListener(v -> redo());

        setupFontSpinner();
        updateUndoRedoButtons();
    }
    private void saveState() {
        if (currentlySelectedView != null) {
            redoStack.clear();
            undoStack.push(new ViewState(currentlySelectedView));
            updateUndoRedoButtons();
        }
    }

    private void undo() {
        if (undoStack.size() > 1) {
            isUndoingOrRedoing = true;
            redoStack.push(undoStack.pop());
            ViewState previousState = undoStack.peek();
            if (previousState != null) {
                previousState.applyTo(currentlySelectedView);
                updateFontSizeDisplay();
            }
            updateUndoRedoButtons();
            isUndoingOrRedoing = false;
        }
    }

    private void redo() {
        if (!redoStack.isEmpty()) {
            isUndoingOrRedoing = true;
            ViewState stateToRestore = redoStack.pop();
            undoStack.push(stateToRestore);
            stateToRestore.applyTo(currentlySelectedView);
            updateFontSizeDisplay(); // NEW: Update display after redo
            updateUndoRedoButtons();

            isUndoingOrRedoing = false;
        }
    }

    private void updateUndoRedoButtons() {
        buttonUndo.setEnabled(undoStack.size() > 1);
        buttonRedo.setEnabled(!redoStack.isEmpty());
    }

    private void setupFontSpinner() {
        List<String> fonts = new ArrayList<>(Arrays.asList("Default", "Lato", "Oswald"));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.custom_spinner_item, fonts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFont.setAdapter(adapter);

        spinnerFont.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            private boolean isUserAction = false;
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (currentlySelectedView != null && isUserAction) {
                    Typeface newTypeface = Typeface.DEFAULT;
                    switch (fonts.get(position)) {
                        case "Lato": newTypeface = ResourcesCompat.getFont(MainActivity.this, R.font.lato_regular); break;
                        case "Oswald": newTypeface = ResourcesCompat.getFont(MainActivity.this, R.font.oswald_regular); break;
                    }
                    currentlySelectedView.setTypeface(newTypeface);
                    updateTextStyle();
                }
                isUserAction = true;
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { isUserAction = false; }
        });
    }

    private void changeTextSize(float sizeChange) {
        if (currentlySelectedView != null) {
            float currentSizeSp = currentlySelectedView.getTextSize() / getResources().getDisplayMetrics().scaledDensity;
            currentlySelectedView.setTextSize(TypedValue.COMPLEX_UNIT_SP, currentSizeSp + sizeChange);
            updateFontSizeDisplay(); // NEW: Update the display
            saveState();
        }
    }
    private void updateFontSizeDisplay() {
        if (currentlySelectedView != null) {
            float currentSizeSp = currentlySelectedView.getTextSize() / getResources().getDisplayMetrics().scaledDensity;
            textViewFontSize.setText(String.valueOf((int) currentSizeSp));
        }
    }

    private void updateTextStyle() {
        if (currentlySelectedView != null) {
            boolean isBold = toggleBold.isChecked();
            boolean isItalic = toggleItalic.isChecked();
            boolean isUnderline = toggleUnderline.isChecked();

            int style;
            if (isBold && isItalic) style = Typeface.BOLD_ITALIC;
            else if (isBold) style = Typeface.BOLD;
            else if (isItalic) style = Typeface.ITALIC;
            else style = Typeface.NORMAL;
            currentlySelectedView.setTypeface(currentlySelectedView.getTypeface(), style);

            if (isUnderline) {
                currentlySelectedView.setPaintFlags(currentlySelectedView.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
            } else {
                currentlySelectedView.setPaintFlags(currentlySelectedView.getPaintFlags() & (~Paint.UNDERLINE_TEXT_FLAG));
            }
            saveState();
        }
    }

    private void updateStyleToggles() {
        if (currentlySelectedView != null) {
            Typeface tf = currentlySelectedView.getTypeface();
            if (tf != null) {
                toggleBold.setChecked(tf.isBold());
                toggleItalic.setChecked(tf.isItalic());
            }
            toggleUnderline.setChecked((currentlySelectedView.getPaintFlags() & Paint.UNDERLINE_TEXT_FLAG) > 0);
        }
    }

    private void showAddTextDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Text");
        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String userText = input.getText().toString();
            if (!userText.isEmpty()) {
                addTextToCanvas(userText);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void addTextToCanvas(String text) {
        final EditText editText = new EditText(this);
        editText.setText(text);
        editText.setTextSize(24);
        editText.setBackground(null);
        editText.setTextColor(Color.BLACK);

        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        editText.setLayoutParams(layoutParams);
        canvasContainer.addView(editText);

        selectView(editText);

        editText.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    dX = view.getX() - event.getRawX();
                    dY = view.getY() - event.getRawY();
                    lastTouchX = event.getRawX();
                    lastTouchY = event.getRawY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    float newX = event.getRawX() + dX;
                    float newY = event.getRawY() + dY;
                    
                    newX = Math.max(0, newX);
                    newX = Math.min(canvasContainer.getWidth() - view.getWidth(), newX);
                    newY = Math.max(0, newY);
                    newY = Math.min(canvasContainer.getHeight() - view.getHeight(), newY);

                    view.setX(newX);
                    view.setY(newY);
                    break;
                case MotionEvent.ACTION_UP:
                    float deltaX = Math.abs(event.getRawX() - lastTouchX);
                    float deltaY = Math.abs(event.getRawY() - lastTouchY);

                    if (deltaX < CLICK_ACTION_THRESHOLD && deltaY < CLICK_ACTION_THRESHOLD) {
                        selectView((EditText) view);
                        showKeyboard(view);
                    } else {
                        saveState();
                    }
                    break;
            }
            return true;
        });

        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!isUndoingOrRedoing) {
                    saveState();
                }
            }
        });

    }

    private void selectView(EditText view) {
        currentlySelectedView = view;
        undoStack.clear();
        redoStack.clear();
        saveState();
        updateStyleToggles();
        updateFontSizeDisplay();
    }

    private void showKeyboard(View view) {
        view.setFocusableInTouchMode(true);
        view.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
    }
}