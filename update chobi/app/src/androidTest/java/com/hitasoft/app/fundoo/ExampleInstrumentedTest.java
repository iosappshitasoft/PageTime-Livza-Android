package com.hitasoft.app.fundoo;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {

    private final String appContext = "com.hitasoft.app.fundoo";

    @Test
    public void testAppContext() {
        assertThat("App context",
                ApplicationProvider.getApplicationContext().getPackageName(), is(equalTo(appContext)));
    }
}