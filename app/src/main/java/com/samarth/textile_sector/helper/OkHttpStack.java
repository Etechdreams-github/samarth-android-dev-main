package com.samarth.textile_sector.helper;

import com.android.volley.toolbox.BaseHttpStack;
import com.android.volley.toolbox.HttpResponse;
import okhttp3.Call;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import android.util.Log;

public class OkHttpStack extends BaseHttpStack {
    private final OkHttpClient client;

    public OkHttpStack(OkHttpClient client) {
        this.client = client;
    }

    @Override
    public HttpResponse executeRequest(com.android.volley.Request<?> request, Map<String, String> additionalHeaders) throws IOException, com.android.volley.AuthFailureError {
        Log.d("SAMARTH_API", ">>> Volley Request: " + request.getUrl());
        OkHttpClient.Builder clientBuilder = client.newBuilder();
        int timeoutMs = request.getTimeoutMs();
        clientBuilder.connectTimeout(timeoutMs, TimeUnit.MILLISECONDS);
        clientBuilder.readTimeout(timeoutMs, TimeUnit.MILLISECONDS);
        clientBuilder.writeTimeout(timeoutMs, TimeUnit.MILLISECONDS);

        Request.Builder okHttpRequestBuilder = new Request.Builder();
        okHttpRequestBuilder.url(request.getUrl());

        Map<String, String> headers = request.getHeaders();
        for (String name : headers.keySet()) {
            okHttpRequestBuilder.addHeader(name, headers.get(name));
        }
        for (String name : additionalHeaders.keySet()) {
            okHttpRequestBuilder.addHeader(name, additionalHeaders.get(name));
        }

        setConnectionParametersForRequest(okHttpRequestBuilder, request);

        OkHttpClient client = clientBuilder.build();
        Request okHttpRequest = okHttpRequestBuilder.build();
        Call okHttpCall = client.newCall(okHttpRequest);
        Response okHttpResponse = okHttpCall.execute();

        int code = okHttpResponse.code();
        ResponseBody body = okHttpResponse.body();
        InputStream content = body != null ? body.byteStream() : null;
        int contentLength = body != null ? (int) body.contentLength() : 0;
        List<com.android.volley.Header> responseHeaders = mapHeaders(okHttpResponse.headers());

        return new HttpResponse(code, responseHeaders, contentLength, content);
    }

    private List<com.android.volley.Header> mapHeaders(Headers headers) {
        List<com.android.volley.Header> responseHeaders = new ArrayList<>();
        for (int i = 0, len = headers.size(); i < len; i++) {
            String name = headers.name(i);
            String value = headers.value(i);
            if (name != null) {
                responseHeaders.add(new com.android.volley.Header(name, value));
            }
        }
        return responseHeaders;
    }

    private static void setConnectionParametersForRequest(Request.Builder builder, com.android.volley.Request<?> request) throws IOException, com.android.volley.AuthFailureError {
        switch (request.getMethod()) {
            case com.android.volley.Request.Method.DEPRECATED_GET_OR_POST:
                byte[] postBody = request.getPostBody();
                if (postBody != null) {
                    builder.post(RequestBody.create(MediaType.parse(request.getPostBodyContentType()), postBody));
                }
                break;
            case com.android.volley.Request.Method.GET:
                builder.get();
                break;
            case com.android.volley.Request.Method.DELETE:
                builder.delete();
                break;
            case com.android.volley.Request.Method.POST:
                builder.post(createRequestBody(request));
                break;
            case com.android.volley.Request.Method.PUT:
                builder.put(createRequestBody(request));
                break;
            case com.android.volley.Request.Method.HEAD:
                builder.head();
                break;
            case com.android.volley.Request.Method.OPTIONS:
                builder.method("OPTIONS", null);
                break;
            case com.android.volley.Request.Method.TRACE:
                builder.method("TRACE", null);
                break;
            case com.android.volley.Request.Method.PATCH:
                builder.patch(createRequestBody(request));
                break;
            default:
                throw new IllegalStateException("Unknown method type.");
        }
    }

    private static RequestBody createRequestBody(com.android.volley.Request<?> request) throws com.android.volley.AuthFailureError {
        byte[] body = request.getBody();
        if (body == null) return null;
        return RequestBody.create(MediaType.parse(request.getBodyContentType()), body);
    }
}



