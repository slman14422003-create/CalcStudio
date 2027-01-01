package com.calc.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public final class LearnActivity extends AppCompatActivity {

    private ListView list;
    private TextView title;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        title = Ui.largeTitle(this, R.string.learn_title);
        list = new ListView(this);
        root.addView(title);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
        list.setOnItemClickListener((p, v, position, id) -> edit(index(position)));
        list.setOnItemLongClickListener((p, v, position, id) -> {
            remove(index(position));
            return true;
        });
        show();
    }

    private int index(int position) {
        return Learn.all(this).length() - 1 - position;
    }

    private void show() {
        JSONArray items = Learn.all(this);
        ArrayList<String> rows = new ArrayList<>();
        for (int i = items.length() - 1; i >= 0; i--) rows.add(items.optJSONObject(i).optString("q"));
        title.setText(getString(R.string.learn_title) + " (" + rows.size() + ")");
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }

    private void edit(int i) {
        JSONArray items = Learn.all(this);
        JSONObject item = items.optJSONObject(i);
        if (item == null) return;
        EditText field = new EditText(this);
        field.setText(item.optString("a"));
        new AlertDialog.Builder(this)
                .setTitle(item.optString("q"))
                .setView(field)
                .setPositiveButton(R.string.learn_save, (d, w) -> {
                    try {
                        item.put("a", field.getText().toString()).put("c", "");
                    } catch (JSONException e) {
                        return;
                    }
                    Learn.write(this, items);
                })
                .setNeutralButton(R.string.learn_delete, (d, w) -> remove(i))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void remove(int i) {
        JSONArray items = Learn.all(this);
        items.remove(i);
        Learn.write(this, items);
        show();
    }
}
