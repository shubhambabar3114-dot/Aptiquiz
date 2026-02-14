package com.bob.quiz1.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bob.quiz1.R;

import java.util.ArrayList; // CORRECTED: Added missing import
import java.util.List;

public class QuestionPaletteAdapter extends RecyclerView.Adapter<QuestionPaletteAdapter.ViewHolder> {

    public interface OnQuestionClickListener {
        void onQuestionClicked(int position);
    }

    private final List<Integer> questionStates; // 0: Unanswered, 1: Answered, 2: Current
    private final OnQuestionClickListener listener;
    private final Context context;

    public QuestionPaletteAdapter(Context context, int questionCount, OnQuestionClickListener listener) {
        this.context = context;
        this.questionStates = new ArrayList<>(questionCount);
        for (int i = 0; i < questionCount; i++) {
            this.questionStates.add(0); // Initialize all as unanswered
        }
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_question_palette, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.questionNumber.setText(String.valueOf(position + 1));
        updateQuestionState(holder, questionStates.get(position));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onQuestionClicked(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return questionStates.size();
    }

    // CORRECTED: Added the missing getQuestionState method
    public int getQuestionState(int position) {
        if (position >= 0 && position < questionStates.size()) {
            return questionStates.get(position);
        }
        return -1; // Return -1 for invalid position
    }

    public void setQuestionState(int position, int state) {
        if (position >= 0 && position < questionStates.size()) {
            questionStates.set(position, state);
            notifyItemChanged(position);
        }
    }

    public void setCurrentQuestion(int position) {
        for (int i = 0; i < questionStates.size(); i++) {
            if (questionStates.get(i) != 1) { // Don't change already answered questions
                 if (i == position) {
                    setQuestionState(i, 2); // Current
                } else {
                    setQuestionState(i, 0); // Unanswered
                }
            }
        }
         notifyDataSetChanged(); // Refresh the whole palette to ensure consistency
    }

    private void updateQuestionState(ViewHolder holder, int state) {
        switch (state) {
            case 1: // Answered
                holder.questionNumber.setBackgroundResource(R.drawable.bg_question_palette_answered);
                break;
            case 2: // Current
                holder.questionNumber.setBackgroundResource(R.drawable.bg_question_palette_current);
                break;
            default: // 0: Unanswered
                holder.questionNumber.setBackgroundResource(R.drawable.bg_question_palette_unanswered);
                break;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView questionNumber;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            questionNumber = itemView.findViewById(R.id.question_number);
        }
    }
}
