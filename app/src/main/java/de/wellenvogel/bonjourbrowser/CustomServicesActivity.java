package de.wellenvogel.bonjourbrowser;

import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class CustomServicesActivity extends AppCompatActivity {

    private static final String PREF_CUSTOM_SERVICES ="customServices";
    private ArrayList<CustomServiceDescription> services=new ArrayList<>();
    private ListView list;
    private ServiceAdapter adapter;
    private Button addButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_services);
        list=(ListView)findViewById(R.id.list);
        adapter=new ServiceAdapter(this,services);
        list.setAdapter(adapter);
        addButton=findViewById(R.id.bt_add);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editService(null);
            }
        });
        loadServices();
        setTitle(R.string.title_activity_custom_services);
    }

    private void loadServices(){
        services.clear();
        SharedPreferences prefs= PreferenceManager.getDefaultSharedPreferences(this);
        String servicesJson=prefs.getString(PREF_CUSTOM_SERVICES,"");
        if (servicesJson != null && ! servicesJson.isEmpty()){
            try {
                JSONArray jsonArray=new JSONArray(servicesJson);
                for (int i=0;i<jsonArray.length();i++){
                    services.add(new CustomServiceDescription(jsonArray.getJSONObject(i)));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void saveServices(){
        JSONArray jsonArray=new JSONArray();
        for (CustomServiceDescription s: services){
            try {
                jsonArray.put(s.toJson());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        SharedPreferences prefs= PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor=prefs.edit();
        editor.putString(PREF_CUSTOM_SERVICES,jsonArray.toString());
        editor.apply();
    }

    private void editService(final CustomServiceDescription service){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        if (service != null) builder.setTitle(service.displayName);
        else builder.setTitle(R.string.add_new_service);
        LayoutInflater inflater = this.getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_edit_service, null);
        final EditText etName=(EditText)view.findViewById(R.id.et_name);
        final EditText etType=(EditText)view.findViewById(R.id.et_type);
        final EditText etScheme=(EditText)view.findViewById(R.id.et_scheme);
        if (service != null){
            etName.setText(service.displayName);
            etType.setText(service.service);
            etScheme.setText(service.protocol);
        }
        builder.setView(view);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (service != null){
                    service.displayName=etName.getText().toString();
                    service.service=etType.getText().toString();
                    service.protocol=etScheme.getText().toString();
                }
                else {
                    services.add(new CustomServiceDescription(
                            etType.getText().toString(),
                            etScheme.getText().toString(),
                            etName.getText().toString(),
                            true
                    ));
                }
                adapter.notifyDataSetChanged();
                saveServices();
            }
        });
        builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        builder.show();
    }


    class ServiceAdapter extends ArrayAdapter<CustomServiceDescription>{

        public ServiceAdapter(@NonNull Context context, ArrayList<CustomServiceDescription> items) {
            super(context, R.layout.custom_service_item,items);
        }

        @NonNull
        @Override
        public View getView(final int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            LayoutInflater inflater = (LayoutInflater) getContext()
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            View rowView = inflater.inflate(R.layout.custom_service_item, parent, false);
            TextView name=rowView.findViewById(R.id.service_name);
            final CustomServiceDescription item=getItem(position);
            name.setText(item.displayName);
            TextView type=rowView.findViewById(R.id.service_type);
            type.setText(item.service);
            TextView scheme=rowView.findViewById(R.id.service_scheme);
            scheme.setText(item.protocol);
            Switch enabled=rowView.findViewById(R.id.enabled);
            enabled.setChecked(item.enabled);
            enabled.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    item.enabled=isChecked;
                    saveServices();
                }
            });
            ImageButton delete=rowView.findViewById(R.id.bt_delete);
            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    services.remove(item);
                    adapter.notifyDataSetChanged();
                    saveServices();
                }
            });
            ImageButton edit=rowView.findViewById(R.id.bt_edit);
            edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    editService(item);
                }
            });
            return rowView;
        }
    }
}
