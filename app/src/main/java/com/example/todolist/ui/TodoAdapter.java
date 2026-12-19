package com.example.todolist.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.data.Todo;
import com.example.todolist.databinding.ItemTodoBinding;

/**
 * 将待办列表绑定到 RecyclerView 条目视图。
 */
public class TodoAdapter extends ListAdapter<Todo, TodoAdapter.TodoViewHolder> {

    public interface Listener {
        void onItemClick(Todo todo);

        void onCompletedChanged(Todo todo, boolean completed);

        void onDeleteClick(Todo todo);
    }

    private static final DiffUtil.ItemCallback<Todo> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Todo>() {
                @Override
                public boolean areItemsTheSame(@NonNull Todo oldItem, @NonNull Todo newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Todo oldItem, @NonNull Todo newItem) {
                    return oldItem.isCompleted() == newItem.isCompleted()
                            && oldItem.getTitle().equals(newItem.getTitle());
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

        void bind(Todo todo) {
            String title = todo.getTitle();
            binding.tvTitle.setText(title);

            // 先清空监听，再设置勾选状态，避免视图复用时误触发上一条数据的回调。
            binding.cbCompleted.setOnCheckedChangeListener(null);
            binding.cbCompleted.setChecked(todo.isCompleted());
            binding.cbCompleted.setOnCheckedChangeListener(
                    (button, checked) -> listener.onCompletedChanged(todo, checked));

            int flags = binding.tvTitle.getPaintFlags();
            if (todo.isCompleted()) {
                flags |= Paint.STRIKE_THRU_TEXT_FLAG;
                binding.tvTitle.setAlpha(0.5f);
            } else {
                flags &= ~Paint.STRIKE_THRU_TEXT_FLAG;
                binding.tvTitle.setAlpha(1f);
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
