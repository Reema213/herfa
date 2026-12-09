package com.example.herfa;

import android.content.Context;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

// The admin PIN dialog (screen A1, Lab 6).
public class PinDialog {

    // Called after a correct PIN.
    public interface OnAdminLoginListener {
        void onAdminLogin();
    }

    // Shows the dialog; a correct PIN turns admin mode on, a wrong one shows a Toast.
    public static void show(final Context context, final OnAdminLoginListener listener) {
        final EditText pinInput = new EditText(context);
        pinInput.setHint(R.string.pin_hint);
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinInput.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
        pinInput.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);

        // Space on both sides so the box does not touch the dialog edges.
        FrameLayout container = new FrameLayout(context);
        int side = (int) (24 * context.getResources().getDisplayMetrics().density);
        container.setPadding(side, 0, side, 0);
        container.addView(pinInput);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(R.string.pin_title);
        builder.setView(container);

        builder.setPositiveButton(R.string.pin_ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String pin = pinInput.getText().toString();
                if (AdminSession.login(context, pin)) {
                    Toast.makeText(context, R.string.pin_correct, Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onAdminLogin();
                    }
                } else {
                    Toast.makeText(context, R.string.pin_wrong, Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton(R.string.pin_cancel, null);
        builder.show();
    }
}