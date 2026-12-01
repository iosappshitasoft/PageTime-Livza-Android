package com.cashgate.chobi.chobi.profile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.databinding.ActivityEditFieldsBinding
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.AppUtils
import com.cashgate.chobi.utils.Constants


class ActivityEditFields : AppCompatActivity() {

    lateinit var bind : ActivityEditFieldsBinding
    var from : String = ""
    var data : String = ""
    var max_length : Int = 30
    private var isNotified = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityEditFieldsBinding.inflate(layoutInflater)
        setContentView(bind.root)
        from = intent.getStringExtra("from").toString()
        data = intent.getStringExtra("data").toString()

        setViews(from,data)


        bind.edtField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun afterTextChanged(editable: Editable) {
                /* if (editable.length > max_length) {
                     Toast.makeText(
                         this@ActivityEditFields,
                         getString(R.string.reachlimt),
                         Toast.LENGTH_SHORT
                     ).show()
                 }*/

                if(from == "name"){
                    if (!editable.isNullOrBlank() && editable[0].isDigit()&& !isNotified) {
                        // The first character is a number, handle it here (e.g., show an error)
//                        bind.edtField.error = "First character cannot be a number"
//                        editable.delete(0, 1)
//                        bind.edtField.text.clear()
                        Toast.makeText(this@ActivityEditFields,
                            getString(R.string.first_character_cannot_be_a_number),Toast.LENGTH_SHORT).show()
                        // Set the flag to true to prevent repeated notifications
                        isNotified = true
                    }else if (editable.isNullOrEmpty() || !editable[0].isDigit()) {
                        // Reset the flag if the user corrects the input
                        isNotified = false
                    }
                }

                bind.charLength.setText("${editable.length}/$max_length")
            }
        })

        bind.cancel.setOnClickListener {
            hideKeyboard(this)

            App.preventMultipleClick(it)
            setResult(RESULT_CANCELED)
            finish()
        }

        bind.save.setOnClickListener {
            App.preventMultipleClick(it)
            val string = bind.edtField.text.toString()
            if (string.isBlank()){
                bind.edtField.error = getString(R.string.oops_empty_field_cannot_be_saved)
            }else if (string.length>max_length){
                bind.edtField.error = getString(R.string.only_characters_are_allowed, max_length.toString())
            }else if(from == "name"&&string[0].isDigit()){
                bind.edtField.error = getString(R.string.first_character_cannot_be_a_number)
            }else if(from == "name"&&string.length<4){
                bind.edtField.error = getString(R.string.minimum_4_characters_needed)
            }else{
                hideKeyboard(this)
                val intent = Intent()
                intent.putExtra("data",bind.edtField.text.toString())
                intent.putExtra("from",from)
                setResult(RESULT_OK, intent)
                finish()
            }
        }

        bind.clearField.setOnClickListener {
            bind.edtField.setText("")
        }

    }

    override fun onBackPressed() {
        super.onBackPressed()
        hideKeyboard(this)
        setResult(RESULT_CANCELED)
        finish()
    }

    private fun setViews(from: String,data:String) {
        when (from) {
            "name"->{
                bind.title.text = getString(R.string.name)
                max_length = Constants.MAX_LENGTH_NAME
                bind.edtField.filters=(arrayOf<InputFilter>(InputFilter.LengthFilter(Constants.MAX_LENGTH_NAME)))
                bind.describtion.setText(
                    getString(
                        R.string.your_nickname_can_only_be_changed_once_every_days,
                        AdminData.profile_name_update_day_limit.toString()
                    ))
            }
            "email"->{
                max_length = 50
                bind.title.text = getString(R.string.add_email)
            }
            "payment"->{
                bind.title.text = getString(R.string.add_paypal)
                max_length = Constants.MAX_LENGTH
                bind.edtField.setFilters(
                    arrayOf<InputFilter>(
                        AppUtils.EMOJI_FILTER
                    )
                )

                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(bind.edtField, InputMethodManager.SHOW_FORCED)
            }
            "bio"->{
                bind.title.text = getString(R.string.add_bio)
                max_length = 60
                /* bind.edtField.setFilters(
                     arrayOf<InputFilter>(
                      InputFilter.LengthFilter(
                             60
                         )
                     )
                 )*/
            }
            "insta"->{
                bind.title.text = getString(R.string.add_inst)
            }
            "facebook"->{
                bind.title.text = getString(R.string.add_facebook)
            }
            else->{
                bind.title.text = from
            }
        }
        data.also { bind.edtField.setText(it)  }
        bind.edtField.setSelection(bind.edtField.text.length)
        bind.edtField.requestFocus()
        bind.charLength.setText("${bind.edtField.text.toString().length}/$max_length")

    }

    /*@Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        View v = getCurrentFocus();

        if ((ev.getAction() == MotionEvent.ACTION_UP || ev.getAction() == MotionEvent.ACTION_MOVE) &&
                v instanceof EditText &&
                !v.getClass().getName().startsWith("android.webkit.")) {
            int scrcoords[] = new int[2];
            v.getLocationOnScreen(scrcoords);
            float x = ev.getRawX() + v.getLeft() - scrcoords[0];
            float y = ev.getRawY() + v.getTop() - scrcoords[1];

            if (x < v.getLeft() || x > v.getRight() || y < v.getTop() || y > v.getBottom())
                hideKeyboard(EditProfileActivity.this);
        }
        return super.dispatchTouchEvent(ev);
    } */
    fun hideKeyboard(activity: Activity) {
        val imm = activity.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(activity.window.decorView.windowToken, 0)
    }
}