package com.example.mazecommandapp;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class ColorCommandAdapter extends RecyclerView.Adapter<ColorCommandAdapter.ViewHolder> {
    private List<ColorCommand> commands;
    private Context context;
    private PreferencesHelper prefsHelper;

    public ColorCommandAdapter(Context context, List<ColorCommand> commands) {
        this.context = context;
        this.commands = commands;
        this.prefsHelper = new PreferencesHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_color_command, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ColorCommand command = commands.get(position);

        // 优化：为颜色预览添加圆角边框
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(command.getColor());
        drawable.setCornerRadius(16f);
        drawable.setStroke(4, 0xFFDDDDDD);
        holder.colorPreview.setBackground(drawable);

        holder.colorName.setText(command.getColorName());
        holder.commandText.setText(command.getCommand());

        holder.btnEdit.setOnClickListener(v -> showEditDialog(command, position));
    }

    @Override
    public int getItemCount() {
        return commands.size();
    }

    private void showEditDialog(ColorCommand command, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        TextInputEditText editText = new TextInputEditText(context);
        editText.setText(command.getCommand());
        editText.setHint(context.getString(R.string.command_hint));
        editText.setPadding(50, 40, 50, 40);
        editText.setTextColor(0xFF2D3436); // 确保文字颜色可见

        builder.setTitle(context.getString(R.string.edit_command))
                .setView(editText)
                .setPositiveButton(context.getString(R.string.save), (dialog, which) -> {
                    String newCommand = editText.getText().toString().trim();
                    if (!newCommand.isEmpty()) {
                        command.setCommand(newCommand);
                        notifyItemChanged(position);
                        prefsHelper.saveColorCommands(commands);
                    }
                })
                .setNegativeButton(context.getString(R.string.cancel), null)
                .show();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        View colorPreview;
        TextView colorName;
        TextView commandText;
        Button btnEdit;

        ViewHolder(View itemView) {
            super(itemView);
            colorPreview = itemView.findViewById(R.id.colorPreview);
            colorName = itemView.findViewById(R.id.colorName);
            commandText = itemView.findViewById(R.id.commandText);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}