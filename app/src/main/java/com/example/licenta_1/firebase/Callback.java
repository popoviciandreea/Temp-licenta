package com.example.licenta_1.firebase;

public interface Callback<R> {
    void runResultOnUiThread(R result);
}
