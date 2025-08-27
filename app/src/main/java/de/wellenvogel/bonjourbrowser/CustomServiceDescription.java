package de.wellenvogel.bonjourbrowser;

import org.json.JSONException;
import org.json.JSONObject;

public class CustomServiceDescription extends ServiceDescription {
    public String displayName;
    public boolean enabled;

    public CustomServiceDescription(String service, String protocol, String displayName, boolean enabled) {
        super(service, protocol, true, R.drawable.ic_language_black_24dp);
        this.displayName = displayName;
        this.enabled = enabled;
    }

    public CustomServiceDescription(JSONObject o) throws JSONException {
        super(o.getString("service"), o.getString("protocol"), true, R.drawable.ic_language_black_24dp);
        this.displayName = o.getString("name");
        this.enabled = o.optBoolean("enabled", true);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("name", displayName);
        o.put("service", service);
        o.put("protocol", protocol);
        o.put("enabled", enabled);
        return o;
    }
}
