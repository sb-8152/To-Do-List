package com.example.todolist.ui;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.data.Todo;
import com.example.todolist.databinding.ItemTodoBinding;

import java.util.Objects;

/**
 * 将待办列表项（Todo + 分类 + 截止日期显示信息）绑定到 RecyclerView。
 */
public class TodoAdapter extends ListAdapter<TodoItemUi, TodoAdapter.TodoViewHolder> {

    public interface Listener {
        void onItemClick(Todo todo);

        void onCompletedChanged(Todo todo, boolean completed);

        void onDeleteClick(Todo todo);
    }

    private static final DiffUtil.ItemCallback<TodoItemUi> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TodoItemUi>() {
                @Override
                public boolean areItemsTheSame(@NonNull TodoItemUi oldItem,
                                               @NonNull TodoItemUi newItem) {
                    return oldItem.todo.getId() == newItem.todo.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull TodoItemUi oldItem,
                                                  @NonNull TodoItemUi newItem) {
                    return oldItem.todo.isCompleted() == newItem.todo.isCompleted()
                            && oldItem.todo.getTitle().equals(newItem.todo.getTitle())
                            && Objects.equals(oldItem.todo.getDueDate(),
                                    newItem.todo.getDueDate())
                            && Objects.equals(oldItem.todo.getCompletedAt(),
                                    newItem.todo.getCompletedAt())
                            && oldItem.categoryLabel.equals(newItem.categoryLabel)
                            && oldItem.categoryColor.equals(newItem.categoryColor)
                            && oldItem.dueLabel.equals(newItem.dueLabel);
                }
            };

    private final Listener listener;

    public TodoAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTodoBinding binding = ItemTodoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TodoViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class TodoViewHolder extends RecyclerView.ViewHolder {

        private final ItemTodoBinding binding;
        private final Listener listener;

        TodoViewHolder(@NonNull ItemTodoBinding binding, @NonNull Listener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(TodoItemUi item) {
            Todo todo = item.todo;
            String title = todo.getTitle();
            binding.tvTitle.setText(title);
            binding.tvCategory.setText(item.categoryLabel);
            try {
                binding.tvCategory.setTextColor(Color.parseColor(item.categoryColor));
            } catch (IllegalArgumentException ignored) {
                binding.tvCategory.setTextColor(0xFF8E8E93);
            }
            if (item.dueLabel == null || item.dueLabel.isEmpty()) {
                binding.tvDueDate.setVisibility(View.GONE);
            } else {
                binding.tvDueDate.setVisibility(View.VISIBLE);
                binding.tvDueDate.setText(item.dueLabel);
            }

            binding.cbCompleted.setOnCheckedChangeListener(null);
            binding.cbCompleted.setChecked(todo.isCompleted());
            binding.cbCompleted.setOnCheckedChangeListener(
                    (button, checked) -> listener.onCompletedChanged(todo, checked));

            int flags = binding.tvTitle.getPaintFlags();
            if (todo.isCompleted()) {
                flags |= Paint.STRIKE_THRU_TEXT_FLAG;
                binding.tvTitle.setAlpha(0.5f);
                binding.tvCategory.setAlpha(0.6f);
            } else {
                flags &= ~Paint.STRIKE_THRU_TEXT_FLAG;
                binding.tvTitle.setAlpha(1f);
                binding.tvCategory.setAlpha(1f);
            }
            binding.tvTitle.setPaintFlags(flags);

            binding.cbCompleted.setContentDescription(
                    binding.getRoot().getContext().getString(
                            todo.isCompleted()
                                    ? R.string.cd_mark_incomplete
                                    : R.string.cd_mark_complete,
                            title));
            binding.btnDelete.setContentDescription(
                    binding.getRoot().getContext().getString(
                            R.string.cd_delete_todo, title));

            binding.getRoot().setOnClickListener(v -> listener.onItemClick(todo));
            binding.btnDelete.setOnClickListener(v -> listener.onDeleteClick(todo));
        }
    }
}
