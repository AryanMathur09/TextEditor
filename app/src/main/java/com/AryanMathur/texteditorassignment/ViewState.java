package com.AryanMathur.texteditorassignment;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.widget.EditText;

public class ViewState {
    private final Editable text;
    private final float x;
    private final float y;
    private final float textSize;
    private final int typefaceStyle;
    private final boolean isUnderlined;

    public ViewState(EditText editText) {
        this.text = new SpannableStringBuilder(editText.getText());
        this.x = editText.getX();
        this.y = editText.getY();
        this.textSize = editText.getTextSize();
        this.typefaceStyle = editText.getTypeface() != null ? editText.getTypeface().getStyle() : Typeface.NORMAL;
        this.isUnderlined = (editText.getPaintFlags() & Paint.UNDERLINE_TEXT_FLAG) > 0;
    }

    public void applyTo(EditText editText) {
        editText.setText(this.text);
        editText.setX(this.x);
        editText.setY(this.y);
        editText.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, this.textSize);
        editText.setTypeface(Typeface.create(editText.getTypeface(), this.typefaceStyle));
        if (this.isUnderlined) {
            editText.setPaintFlags(editText.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        } else {
            editText.setPaintFlags(editText.getPaintFlags() & (~Paint.UNDERLINE_TEXT_FLAG));
        }
    }
}