package samarth.mot.com.Common;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

import samarth.mot.com.Activity.MyApplication;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.R;

public class NetworkRequest {

    private Context context;
    private JSONObject body;
    private Map<String, String> headers;
    private Map<String, String> params;
    private String url;
    private listeners listener;
    private MyApplication app;

    public NetworkRequest(Context context, String url) {
        this.context = context;
        this.url = url;
        app = MyApplication.getInstance();
    }

    public void setBody(JSONObject jsonBody) {
        this.body = jsonBody;
    }
    public void setParams(Map<String, String> params) {
        this.params = params;
    }


    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public void makeRequest(final listeners listner, boolean get) {
        if (ConnectivityReceiver.isConnected()) {
            Log.d("network", "url=" + url);
            this.listener = listner;
            int type = Request.Method.POST;
            if (get)
                type = Request.Method.GET;
            app.getRequestQueue().getCache().invalidate(url, true);
            StringRequest jsonObjectRequest = new StringRequest(type, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d("login", "response=" + response);
                    listner.onResponse(response);

                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    Log.d("main", "error=" + volleyError);

                    String errorMsg = volleyError.toString();
                    NetworkResponse response = volleyError.networkResponse;
                    if (response != null && response.data != null) {
                        try {
                            String res = new String(response.data,
                                    HttpHeaderParser.parseCharset(response.headers, "utf-8"));
                            Log.e("main", "error response=" + res);
                            errorMsg = res;
                        } catch (UnsupportedEncodingException e1) {
                            e1.printStackTrace();
                        }
                    }
                    listner.onError(errorMsg);
                }
            }) {


                @Override
                public String getBodyContentType() {
                    if (body != null) {
                        return "application/json; charset=utf-8";
                    }
                    return super.getBodyContentType();
                }

                @Override
                public byte[] getBody() throws AuthFailureError {
                    try {
                        if (body != null) {
                            Log.d("network_body", body.toString());
                            return body.toString().getBytes("utf-8");
                        }
                        return super.getBody();
                    } catch (UnsupportedEncodingException uee) {
                        VolleyLog.wtf("Unsupported Encoding while trying to get the bytes using utf-8");
                        return null;
                    }
                }

                @Override
                protected Map<String, String> getParams() {


                    Log.d("register", "params=" + params);
                    if(params!=null)
                        return params;
                    else {
                        Map<String, String> params = new HashMap<String, String>();
                        return params;
                    }
                }


                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {


                    Map<String, String> params = new HashMap<String, String>();
                    if (headers == null)
                        return params;
                    else {
                        Log.d("home", "headers=" + new JSONObject(headers));
                        return headers;
                    }

                }

                @Override
                protected Response<String> parseNetworkResponse(NetworkResponse response) {
                    try {
                        String utf8String = new String(response.data, "UTF-8");

                        return Response.success(utf8String, HttpHeaderParser.parseCacheHeaders(response));
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }

                    return super.parseNetworkResponse(response);
                }

            };

            app.addToRequestQueue(jsonObjectRequest);
        }
        else
        {
            AppUtils.showToast(context, context.getString(R.string.check_internet));
        }

    }

    public interface listeners {
        public void onResponse(String response);

        public void onError(String error);

    }






}
