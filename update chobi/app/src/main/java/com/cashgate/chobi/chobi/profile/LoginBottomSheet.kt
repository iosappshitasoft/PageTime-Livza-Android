package com.cashgate.chobi.chobi.profile

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.text.Html
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.ActivityLoginMobile
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack
import com.cashgate.chobi.chobi.AlertBtmsheet
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.DialogInterest
import com.cashgate.chobi.chobi.DialogProfile
import com.cashgate.chobi.chobi.DialogProfileImage
import com.cashgate.chobi.chobi.PrivacyActivity
import com.cashgate.chobi.databinding.BtmsheetLoginBinding
import com.cashgate.chobi.db.DBHelper
import com.cashgate.chobi.helper.AppWebSocket
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.helper.callback.OnOkClickListener
import com.cashgate.chobi.model.AddDeviceRequest
import com.cashgate.chobi.model.AdminMessageResponse
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileRequest
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.model.ReferFriendResponse
import com.cashgate.chobi.model.SignInRequest
import com.cashgate.chobi.model.SignInResponse
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.AppUtils
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.DevicePref
import com.cashgate.chobi.utils.InfoUtils.getVersionName
import com.cashgate.chobi.utils.Logging
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.TransparentProgressDialog
import com.cashgate.chobi.utils.Util
import com.cashgate.chobi.utils.api.ApiClient
import com.cashgate.chobi.utils.api.ApiInterface
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.android.gms.auth.api.Auth
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.permissionx.guolindev.PermissionX
import com.permissionx.guolindev.callback.RequestCallback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import timber.log.Timber
import java.io.IOException
import java.io.InputStream
import java.net.URL
import java.util.Locale

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2025 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 06/02/25.
 * cashgate-chobi-android project.
 *//*class LoginBottomSheet(@get:JvmName("getAdapterContext")val context:Context,*/

/*class LoginBottomSheet @JvmOverloads constructor (@get:JvmName("getAdapterContext")val context:Context,
     val from:String,
     val onLoginCompleted:()->Unit): BottomSheetDialogFragment() {

         lateinit var bind:BtmsheetLoginBinding
         lateinit var api:ApiInterface

    var mGoogleSignInClient: GoogleSignInClient? = null
    var mFusedLocationClient: FusedLocationProviderClient? = null
    var lat:Double = 0.0
    var lng:Double = 0.0
    var dbHelper:DBHelper?=null

    var mobileResultLauncher:ActivityResultLauncher<Intent>? = registerForActivityResult(FirebaseAuthUIActivityResultContract(),object: ActivityResultCallback<FirebaseAuthUIAuthenticationResult>{
        override fun onActivityResult(result: FirebaseAuthUIAuthenticationResult) {
            if(result.resultCode == RESULT_OK){
                val user = FirebaseAuth.getInstance().currentUser
                user?.let {
                    signIn(it.phoneNumber.toString(),
                        Constants.TAG_PHONENUMBER,
                        null,
                        null,
                        null)
                }
                AuthUI.getInstance().signOut(context)
                    .addOnCompleteListener {

                    }
            }
        }

    })

         companion object{
             var contxt:Context? = null
             var fragManager:FragmentManager? =null
             lateinit var dialog : LoginBottomSheet
             private const val TAG = "LoginBottomSheet"
             const val RC_SIGN_IN = 9001
             fun getInstance(
                 context: Context,
                 fm:FragmentManager,
                 from:String,
                 onLoginCompleted: () -> Unit
             ):LoginBottomSheet{
                 dialog = LoginBottomSheet(
                     context,
                     from,
                     onLoginCompleted
                 )

                 contxt = context
                 fragManager = fm
                 if(dialog.isVisible.not()){
                     dialog.show(fm,TAG)
                 }
                 return dialog
             }
         }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)

    }


    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = BtmsheetLoginBinding.inflate(layoutInflater)
        api = ApiClient.getClient(requireActivity()).create(ApiInterface::class.java)
        dbHelper = DBHelper.getInstance(context)
        return bind.root
    }


 */

class LoginBottomSheet : BottomSheetDialogFragment() {

    lateinit var passedContext: Context  // Keep context as non-nullable
    lateinit var from: String
    lateinit var onLoginCompleted: Function0<Unit>

    lateinit var bind: BtmsheetLoginBinding
    lateinit var api: ApiInterface

    var mGoogleSignInClient: GoogleSignInClient? = null
    var mFusedLocationClient: FusedLocationProviderClient? = null
    var lat: Double = 0.0
    var lng: Double = 0.0
    var dbHelper: DBHelper? = null

    private var mobileResultLauncher: ActivityResultLauncher<Intent>? =
        registerForActivityResult(FirebaseAuthUIActivityResultContract(),
            object : ActivityResultCallback<FirebaseAuthUIAuthenticationResult> {
                override fun onActivityResult(result: FirebaseAuthUIAuthenticationResult) {
                    if (result.resultCode == RESULT_OK) {
                        val user = FirebaseAuth.getInstance().currentUser
                        user?.let {
                            signIn(
                                it.phoneNumber.toString(),
                                Constants.TAG_PHONENUMBER,
                                null,
                                null,
                                null
                            )
                        }
                        AuthUI.getInstance().signOut(requireContext()).addOnCompleteListener {}
                    }
                }
            })

    companion object {
        var contxt: Context? = null
        var fragManager: androidx.fragment.app.FragmentManager? = null
        lateinit var dialog: LoginBottomSheet

        private const val TAG = "LoginBottomSheet"
        const val RC_SIGN_IN = 9001
        private const val ARG_FROM = "arg_from"

        fun getInstance(
            context: Context,
            fm: FragmentManager,
            from: String,
            onLoginCompleted: Function0<Unit>
        ): LoginBottomSheet {
            dialog = LoginBottomSheet()
            dialog.passedContext = context // Passed context is now non-null
            dialog.from = from
            dialog.onLoginCompleted = onLoginCompleted
            val args = Bundle()
            args.putString("from", from)
            dialog.arguments = args
            contxt = context
            fragManager = fm

           /* val args = Bundle()
            args.putString(ARG_FROM, from)
            dialog.arguments = args*/

            if (!dialog.isVisible) {
                dialog.show(fm, TAG)
            }
            return dialog
        }

        @JvmStatic
        fun dismissIfShowing() {
            if (!::dialog.isInitialized || !dialog.isAdded) {
                return
            }
            try {
                dialog.onLoginCompleted()
            } catch (t: Throwable) {
                Log.e(TAG, "onLoginCompleted threw an exception", t)
            }
            val fm = dialog.parentFragmentManager
            if (fm.isStateSaved) {
                dialog.dismissAllowingStateLoss()
            } else {
                dialog.dismiss()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)

        arguments?.getString("from")?.let {
            from = it
        } ?: run {
            from = "" // default if not provided
        }

       // Log.e(TAG,"FROM TESTS : " + from +"hi")
    }

    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = BtmsheetLoginBinding.inflate(layoutInflater)
        api = ApiClient.getClient(requireActivity()).create(ApiInterface::class.java)

        // Use requireContext() instead of context
        dbHelper = DBHelper.getInstance(requireContext())  // Safely use context here

        return bind.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        val gso = GoogleSignInOptions.Builder(
            GoogleSignInOptions.DEFAULT_SIGN_IN
        ).requestEmail()
            .requestProfile().build()

        mGoogleSignInClient = GoogleSignIn.getClient(requireActivity(),gso)

        bind.termsTV.text = Html.fromHtml(getString(R.string.terms_and_conditions_des))
        clickListeners()
    }

    private fun clickListeners(){
        bind.btnGoogle.setOnClickListener {
            App.preventMultipleClick(it)
            getLastLocation("google")
        }

        bind.btnMobile.setOnClickListener {
            App.preventMultipleClick(it)
            getLastLocation("mobile")
        }

        bind.btnWhatsApp.setOnClickListener {
            App.preventMultipleClick(it)
            getLastLocation("twilio")
        }

        bind.termsTV.setOnClickListener {
            App.preventMultipleClick(it)
            Intent(requireActivity(),PrivacyActivity::class.java).apply {
                startActivity(this)
            }
        }
    }

    private fun googleLogout(){
        if(mGoogleSignInClient!=null){
            mGoogleSignInClient?.let {
                it.signOut()
                    .addOnCompleteListener(requireActivity()) {

                    }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLastLocation(from:String){
        val permission = listOf(
            ACCESS_FINE_LOCATION,
            ACCESS_COARSE_LOCATION
        )

        requestPermissionIfNeeded(
            permission
        ) { allGranted, grantedList, deniedList ->

            if(allGranted){
                if(isLocationEnabled()){
                    mFusedLocationClient?.let {
                        it.lastLocation.addOnCompleteListener {task->
                            if(task.isSuccessful){
                                val location = task.getResult()
                                if(location==null){
                                    requestNetworkLocationData()
                                }else{
                                    lat = location.latitude
                                    lng = location.longitude
                                    getLocationAsync(lat, lng)
                                }
                            }
                        }
                    }

                    when(from){
                        "google"->{
                            mGoogleSignInClient?.let{
                                googleLogout()
                                startActivityForResult(it.signInIntent, RC_SIGN_IN)
                            }
                        }"mobile"->verifyMobileNumber()
                        "twilio"->{
                            Intent(requireActivity(),ActivityLoginMobile::class.java).apply {
                                startActivity(this)
                            }
                        }
                    }
                }else{
                    AlertBtmsheet.getInstance(
                        requireActivity(),
                        childFragmentManager,
                        "locationDisable",
                        "",
                        onPositiveBtnClicked = {
                            startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                        },
                        onNegativeBtnClicked = {}
                    )
                }

            }

        }

    }

    private fun verifyMobileNumber() {
        val providers = listOf(AuthUI.IdpConfig.PhoneBuilder().build())
        mobileResultLauncher?.launch(
            AuthUI.getInstance().createSignInIntentBuilder()
                .setAvailableProviders(providers)
                .setTheme(R.style.CustomFirebase)
                .setIsSmartLockEnabled(false)
                .build()
        )
    }

    @SuppressLint("MissingPermission")
    private fun requestNetworkLocationData(){

        if(isAdded) {
            val mLocationRequest = LocationRequest().apply {
                priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                interval = 5
                fastestInterval = 0
                numUpdates = 1
            }
            val mLocationCallback: LocationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    val mLastLocation = locationResult.lastLocation
                    lat = mLastLocation.latitude
                    lng = mLastLocation.longitude
                    getLocationAsync(lat, lng)
                }
            }

            mFusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
            mFusedLocationClient?.requestLocationUpdates(
                mLocationRequest,
                mLocationCallback,
                Looper.getMainLooper()
            )
        }

    }

    private fun getLocationAsync(lat: Double, lng: Double) {
        val appContext = context?.applicationContext
        if (appContext == null) {
            Log.w("LoginBottomSheet", "Context unavailable, skipping reverse geocoding")
            return
        }

        Thread {
            val location = resolveLocation(appContext, lat, lng)
            GetSet.setLocation(location)
        }.start()
    }

    private fun resolveLocation(context: Context, lat: Double, lng: Double): String {
        var location = ""
        try {
            val geoCoder = Geocoder(context, Locale.US)
            val addresses = geoCoder.getFromLocation(lat, lng, 1)

            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                location = listOfNotNull(address.locality, address.adminArea, address.countryName)
                    .joinToString(", ")
            } else {
                Log.w("LoginBottomSheet", "No address found for lat=$lat lng=$lng")
            }
        } catch (e: IOException) {
            Log.e("LoginBottomSheet", "Reverse geocode failed", e)
        } catch (e: Exception) {
            Log.e("LoginBottomSheet", "Unexpected reverse geocode error", e)
        }
        return location
    }

    private fun isLocationEnabled():Boolean{
        val locationManager = requireActivity().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER)
    }

    private fun requestPermissionIfNeeded(
        permission: List<String>,
        requestCallback: RequestCallback?
    ) {
        var allGranted = true
        permission.forEach {
            if (ContextCompat.checkSelfPermission(requireContext(), it) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false
            }
        }

        if (allGranted) {
            requestCallback?.onResult(true, permission, emptyList())
            return
        }

        PermissionX.init(requireActivity())
            .permissions(permission)
            .onExplainRequestReason { scope, deniedList ->
                context?.let { ctx ->
                    val msg = ctx.getString(R.string.permission_explain_location)
                    scope.showRequestReasonDialog(deniedList, msg, ctx.getString(R.string.ok))
                }
            }
            .onForwardToSettings { scope, deniedList ->
                context?.let { ctx ->
                    val msg = ctx.getString(R.string.settings_location)
                    scope.showForwardToSettingsDialog(deniedList, msg, ctx.getString(R.string.settings))
                }
            }
            .request { allGrantedResult, grantedList, deniedList ->
                requestCallback?.onResult(allGrantedResult, grantedList, deniedList)
            }
    }


//    private fun requestPermissionIfNeeded(permission: List<String>, requestCallback: RequestCallback?) {
//        var allGranred = true
//        permission.forEach {
//            if(ContextCompat.checkSelfPermission(requireContext(),it) != PackageManager.PERMISSION_GRANTED ){
//                allGranred = false
//            }
//        }
//
//        if(allGranred){
//            requestCallback?.onResult(true,permission, emptyList())
//            return
//        }
//
//        PermissionX.init(requireActivity()).permissions(permission)
//            .onExplainRequestReason{scope,deniedList->
//                val msg = getString(R.string.permission_explain_location)
//                scope.showRequestReasonDialog(deniedList,msg,getString(R.string.ok))
//            }.onForwardToSettings{scope,deniedList->
//                val msg = getString(R.string.settings_location)
//                scope.showForwardToSettingsDialog(deniedList,msg,getString(R.string.settings))
//            }.request{allGranred,grantedList,deniedList->
//                requestCallback?.onResult(
//                    allGranred,
//                    grantedList,
//                    deniedList
//                )
//            }
//
//    }

    private fun signIn(Id:String,
                       type:String,
                       email:String?,
                       name:String?,
                       image:String?){
        if(NetworkReceiver.isConnected()){
            showLoading()
            val deviceId = android.provider.Settings.Secure.getString(requireContext().contentResolver,android.provider.Settings.Secure.ANDROID_ID)
            val request = SignInRequest().apply {
                loginId = Id
                this.type = type
                location = GetSet.getLocation()+""
                device_id = deviceId
            }

            Log.e(TAG, "signIn: params::"+Gson().toJson(request) )

            api.callSignIn(request)
                .enqueue(object:Callback<SignInResponse>{
                    override fun onResponse(
                        call: Call<SignInResponse>,
                        response: Response<SignInResponse>
                    ) {
                        if(response.isSuccessful){
                            Log.e(TAG, "onResponse: SignIn:"+Gson().toJson(response.body()) )
                            val signIn = response.body()
                            if(signIn!=null && signIn.status == Constants.TAG_TRUE){
                                GetSet.setLogged(true)
                                SharedPref.putBoolean(SharedPref.IS_LOGGED,true)
                                SharedPref.putString(SharedPref.LOGIN_ID, Id.toString())
                                SharedPref.putString(SharedPref.LOGIN_TYPE,type)
                                if(type == Constants.TAG_FACEBOOK){
                                    SharedPref.putString(SharedPref.FACEBOOK_NAME,name)
                                    SharedPref.putString(SharedPref.FACEBOOK_EMAIL,email)
                                    SharedPref.putString(SharedPref.FACEBOOK_IMAGE,image)
                                }
                                GetSet.setLoginId(Id.toString())
                                GetSet.setLoginType(type)
                                if(signIn.isAccountExists.not()){
                                    Log.d(TAG, "onResponsee_singuup: ")
                                    hideLoading()
                                    GetSet.setLogged(true)
                                    SharedPref.putBoolean(SharedPref.IS_LOGGED,true)
                                    showProfileSignupDialog(requireContext(),childFragmentManager,from)
                                }else{
                                    // App.makeToast(signin.getLocation());
                                    GetSet.setUserId(signIn.userId)
                                    //Aug4
                                    com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserId(signIn.userId)
                                    com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserName(signIn.name)
                                    GetSet.setLoginId(signIn.loginId)
                                    GetSet.setName(signIn.name)
                                    GetSet.setDob(signIn.dob)
                                    GetSet.setAge(signIn.age)
                                    GetSet.setGender(signIn.gender)

                                    GetSet.setRefreshToken(signIn.refreshtoken)
                                    SharedPref.putString("refresh_token", signIn.refreshtoken)
                                    /*GetSet.setLocation(signin.getLocation());*/
                                    GetSet.setAuthToken(signIn.authToken)
                                    GetSet.setUserImage(signIn.userImage)
                                    GetSet.setFollowersCount("0")
                                    GetSet.setFollowingCount("0")
                                    GetSet.setInterestsCount(0)
                                    GetSet.setFriendsCount(0)
                                    GetSet.setUnlocksLeft(0)
                                    GetSet.setGems(0f)
                                    GetSet.setGifts(0L)
                                    GetSet.setPremiumMember(Constants.TAG_TRUE)
                                    GetSet.setPremiumExpiry("")
                                    GetSet.setPrivacyAge(signIn.privacyAge)
                                    GetSet.setPrivacyContactMe(signIn.privacyContactMe)
                                    GetSet.setFollowNotification(signIn.followNotification)
                                    GetSet.setChatNotification(signIn.chatNotification)
                                    GetSet.setShowNotification(signIn.showNotification)
                                    GetSet.setInterestNotification(signIn.interestNotification)

                                    GetSet.setPremiumMember(signIn.premiumMember)


                                    AppUtils.callerList.clear()
                                    AppUtils.callerList.add(GetSet.getUserId())

                                    SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId())
                                    SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId())
                                    SharedPref.putString(SharedPref.NAME, GetSet.getName())
                                    SharedPref.putString(SharedPref.DOB, GetSet.getDob())
                                    SharedPref.putString(SharedPref.AGE, GetSet.getAge())
                                    SharedPref.putString(SharedPref.GENDER, GetSet.getGender())

                                    /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                                    SharedPref.putString(
                                        SharedPref.AUTH_TOKEN,
                                        GetSet.getAuthToken()
                                    )
                                    SharedPref.putString(
                                        SharedPref.USER_IMAGE,
                                        GetSet.getUserImage()
                                    )
                                    SharedPref.putString(
                                        SharedPref.FOLLOWERS_COUNT,
                                        GetSet.getFollowersCount()
                                    )
                                    SharedPref.putString(
                                        SharedPref.FOLLOWINGS_COUNT,
                                        GetSet.getFollowingCount()
                                    )
                                    SharedPref.putInt(
                                        SharedPref.INTEREST_COUNT,
                                        GetSet.getInterestsCount()
                                    )
                                    SharedPref.putInt(
                                        SharedPref.FRIENDS_COUNT,
                                        GetSet.getFriendsCount()
                                    )
                                    SharedPref.putInt(
                                        SharedPref.UNLOCKS_LEFT,
                                        GetSet.getUnlocksLeft()
                                    )
                                    SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems())
                                    SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts())
                                    SharedPref.putString(
                                        SharedPref.IS_PREMIUM_MEMBER,
                                        GetSet.getPremiumMember()
                                    )
                                    SharedPref.putString(
                                        SharedPref.PREMIUM_EXPIRY,
                                        GetSet.getPremiumExpiry()
                                    )
                                    SharedPref.putString(
                                        SharedPref.PRIVACY_AGE,
                                        GetSet.getPrivacyAge()
                                    )
                                    SharedPref.putString(
                                        SharedPref.PRIVACY_CONTACT_ME,
                                        GetSet.getPrivacyContactMe()
                                    )
                                    SharedPref.putString(
                                        SharedPref.IS_PREMIUM_MEMBER,
                                        GetSet.getPremiumMember()
                                    )
                                    SharedPref.putString(
                                        SharedPref.TAG_ACCESS_TOKENS,
                                        signIn.authToken
                                    )

                                    addDeviceID()
                                }
                            } else if (signIn!=null && signIn.status == Constants.TAG_ACCOUNT_BLOCKED) {
                                App.makeToast(getString(R.string.contact_admin_desc))
                                hideLoading()
                            } else if (signIn!=null && signIn.status == "accountdeleted") {
                                hideLoading()
                                opendeleteDialog()
                            } else {
                                App.makeToast(getString(R.string.something_went_wrong))
                                hideLoading()
                            }

                        } else {
                            App.makeToast(getString(R.string.something_went_wrong))
                            hideLoading()
                        }
                    }

                    override fun onFailure(call: Call<SignInResponse>, t: Throwable) {
                        Log.e(TAG, "onFailure: SignIn ",t )
                    }

                })
        }
    }


    private fun addDeviceID(from:String="signin"){

        val token = DevicePref.getInstance(context).deviceToken
     //   val deviceId = Settings.Secure.getString(requireContext().contentResolver,Settings.Secure.ANDROID_ID)
        val ctx = context ?: return
        val deviceId = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID)
        val request = AddDeviceRequest().apply {
            userId = GetSet.getUserId()
            deviceToken = token
            deviceType = Constants.TAG_DEVICE_TYPE
            this.deviceId = deviceId
            deviceModel = AppUtils.getDeviceName()
            appVersion = getVersionName(requireActivity())
        }
        Log.e(TAG, "addDeviceID: params::"+Gson().toJson(request) )

        api.pushSignIn(request)
            .enqueue(object: Callback<Map<String,String>>{
                override fun onResponse(
                    call: Call<Map<String, String>>,
                    response: Response<Map<String, String>>
                ) {
                    if(response.isSuccessful){
                        Log.e(TAG, "onResponse: addDeviceID:"+Gson().toJson(response.body()) )

                        if(from == "signup") {
                            if (SharedPref.getString(SharedPref.FACEBOOK_IMAGE, null) != null) {
                                try {
                                    Logging.e(
                                        TAG, "onResponse:fbImage " + SharedPref.getString(
                                            SharedPref.FACEBOOK_IMAGE, null
                                        )
                                    )
                                    val imageStream = URL(
                                        SharedPref.getString(
                                            SharedPref.FACEBOOK_IMAGE,
                                            null
                                        )
                                    ).openStream()
                                    uploadImage(AppUtils.getBytes(imageStream))
                                } catch (e: java.lang.Exception) {
                                    Logging.e(TAG, "onResponse: " + e.message)
                                    e.printStackTrace()
                                }
                            } else {
                                dialogProfile?.hideLoading()
                                getUserProfile(GetSet.getUserId())
                                showInterest("addDevice")
                            }
                        }else{
                            addAdminMessages();
                        goToMain("addDeviceID")
                        }

                    }
                }

                override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                    Log.e(TAG, "onFailure: addDeviceId",t )
                }
            })
    }

    private fun addAdminMessages(){
        val msgAt = (System.currentTimeMillis()/1000).toString()
        val createdAt = AppUtils.getCurrentUTCTime(context)
        val messageData = AdminMessageResponse().MessageData().apply {
            msgFrom = Constants.TAG_ADMIN
            msgId = GetSet.getUserId()+(System.currentTimeMillis()/1000)
            msgType = Constants.TAG_TEXT
            msgData= AdminData.welcomeMessage+""
            this.msgAt = msgAt
            this.createaAt = createdAt
        }
        dbHelper?.addAdminMessage(messageData)
        var unseenCount = dbHelper?.
        getUnseenMessagesCount(GetSet.getUserId())
        unseenCount = unseenCount?.plus(1)
        unseenCount?.let {
            dbHelper?.addAdminRecentMessage(messageData,
                it
            )
        }
    }

    private fun goToMain(from:String){
        Log.e(TAG, "goToMain: ::::::::$from")

        if(GetSet.getUserId()!=null){
            AppWebSocket.mInstance = null;
            AppWebSocket.getInstance(context)
        }
        hideLoading()
        if(GetSet.getName()!=null){

            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserId(
                GetSet.getUserId()
            )

            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserName(
                GetSet.getName()
            )

            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setToken(
                GetSet.getAuthToken()
            )

            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setImageUrl(
              GetSet.getUserImage()
            )

            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setStream_base_url(
                GetSet.getStreamBaseUrl()
            )

            signInZEGOSDK(
                GetSet.getUserId(),
                GetSet.getName()
            ){errorCode,message->
                Log.e(TAG, "goToMain: ::::ZEGO Login:$errorCode  $message")
            }
        }
      //  onLoginCompleted()
        //sep1 newly added
        try {
            onLoginCompleted()
        } catch (t: Throwable) {
            Log.e(TAG, "onLoginCompleted threw an exception", t)
        }
        if (isAdded) {
            val fm = parentFragmentManager
            if (fm.isStateSaved) {
                dismissAllowingStateLoss()
            } else {
                dismiss()
            }
        }

    }

    private fun opendeleteDialog(){
        AlertBtmsheet.getInstance(requireContext(),childFragmentManager,"deleteAccDialog",
            "",
            onPositiveBtnClicked = {

            }, onNegativeBtnClicked = {

            })
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
       if(requestCode == RC_SIGN_IN){
           val result = data?.let { Auth.GoogleSignInApi.getSignInResultFromIntent(it) }
           result?.let {
               if(it.isSuccess){
                   val acc = result.signInAccount
                   if (acc != null) {
                       handleSignInResult(acc)
                   } else {

                   }
               }else{
                   val errorCode = it.status.statusCode
                   Log.e(TAG, "onActivityResult: Sign In error: "+errorCode )
               }
           }
       }
    }

    private fun handleSignInResult(acc: GoogleSignInAccount) {
        try{
            val account = acc
            val profileData = if(account.photoUrl == null)"" else account.photoUrl.toString()
         /*   val map = hashMapOf(
                "google" to Constants.TAG_TYPE,
                account.email to Constants.TAG_EMAIL,
                account.id to Constants.TAG_ID,
                account.displayName to Constants.TAG_FIRST_NAME,
                "" to Constants.TAG_LAST_NAME,
                profileData to Constants.TAG_IMAGE_URL
            )*/

            signIn(
                account.email.toString(),
                "google",
                account.email,
                account.displayName,
                profileData
            )
        }catch (e:Exception){
            e.printStackTrace()
        }
    }


    var interestDialog: DialogInterest? = null
    var dialogProfile: DialogProfile?=null
    var dialogProfileImage: DialogProfileImage? = null
    fun showProfileSignupDialog(context1: Context, fm: FragmentManager, from: String) {
        if (fm.isStateSaved) {
            // Activity state already saved → skip or post delayed
            return
        }
        dialogProfile = DialogProfile().apply {
            context = context1
            isCancelable = false
            setCallBack { obj, from ->
                if (NetworkReceiver.isConnected()) {
                    val signupRequest = obj as SignInRequest
                    showProfileImageDialog(context1, fm, from, signupRequest)
                }
            }
        }
        dialogProfile?.show(fm, from)
    }



    fun showProfileImageDialog(context1: Context,fm:FragmentManager,from:String,request:SignInRequest){
        dialogProfileImage = DialogProfileImage().apply {
            context = context1
            isCancelable = false
            setCallBack{obj,bio->
                val imageStream = obj as InputStream?
                this.showLoading()
                request.bio = bio
                signUp(request,imageStream)
            }

            show(fm,from)
        }
    }


    private fun signUp(request: SignInRequest, imageStream: InputStream?) {
        request.user_name_updated_on = Util.getCurrentDate()

        Timber.d("onResponse: signup %s", App.getGsonPrettyInstance().toJson(request))

        val call: Call<SignInResponse> = api.callSignUp(request)
        call.enqueue(object : Callback<SignInResponse?> {
            override fun onResponse(
                call: Call<SignInResponse?>,
                response: Response<SignInResponse?>
            ) {
                val signin = response.body()
                Log.d(
                    TAG,
                    "onResponse_response: $response"
                )

                val responseBody = response.body()
                if (responseBody != null) {
                    // Process responseBody
                    val status = responseBody.status // Example
                    if(status != null){
                        // crash log fixes
                        if (signin!!.status != null && signin!!.status != "" && signin!!.status == Constants.TAG_TRUE) {
                            GetSet.setUserId(signin!!.userId)
                            //Aug4
                            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserId(signin!!.userId)
                            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserName(signin!!.name)

                            GetSet.setLoginId(signin!!.loginId)
                            GetSet.setName(signin!!.name)
                            GetSet.setUserName(signin!!.userName)
                            GetSet.setDob(signin!!.dob)
                            GetSet.setAge(signin!!.age)
                            GetSet.setGender(signin!!.gender)
                            GetSet.setAuthToken(signin!!.authToken)
                            GetSet.setFollowersCount("0")
                            GetSet.setFollowingCount("0")
                            GetSet.setGems(0f)
                            GetSet.setGifts(0L)
                            GetSet.setPremiumMember(Constants.TAG_FALSE)
                            GetSet.setPremiumExpiry("")
                            GetSet.setPrivacyAge(signin!!.privacyAge)
                            GetSet.setPrivacyContactMe(signin!!.privacyContactMe)
                            GetSet.setFollowNotification(signin!!.followNotification)
                            GetSet.setChatNotification(signin!!.chatNotification)
                            GetSet.setShowNotification(signin!!.showNotification)
                            GetSet.setRefreshToken(signin!!.refreshtoken)
                            SharedPref.putString("refresh_token", signin!!.refreshtoken)

                            /*GetSet.setPostCommand(signin.getCommentPrivacy());
                            GetSet.setSendMessage(profile.getMessagePrivacy());*/
                            SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId())
                            SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId())
                            SharedPref.putString(SharedPref.NAME, GetSet.getName())
                            SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName())
                            SharedPref.putString(SharedPref.DOB, GetSet.getDob())
                            SharedPref.putString(SharedPref.AGE, GetSet.getAge())
                            SharedPref.putString(SharedPref.GENDER, GetSet.getGender())
                            SharedPref.putString(SharedPref.AUTH_TOKEN, GetSet.getAuthToken())
                            SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount())
                            SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount())
                            SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems())
                            SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts())
                            SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos())
                            SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember())
                            SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry())
                            SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge())
                            SharedPref.putString(
                                SharedPref.PRIVACY_CONTACT_ME,
                                GetSet.getPrivacyContactMe()
                            )
                            SharedPref.putString(
                                SharedPref.FOLLOW_NOTIFICATION,
                                GetSet.getFollowNotification()
                            )
                            SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification())
                            SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification())

                            if (!TextUtils.isEmpty(SharedPref.getString(SharedPref.REFERAL_CODE, ""))) {
                                updateGems(SharedPref.getString(SharedPref.REFERAL_CODE, ""))
                            }
                            addDeviceID("signup")
                            AppUtils.callerList.clear()
                            AppUtils.callerList.add(GetSet.getUserId())
                            addAdminMessages()


                            signInZEGOSDK(
                                GetSet.getUserId(), GetSet.getName(),
                                ZEGOSDKCallBack { errorCode: Int, message: String? ->
                                    if (errorCode == 0 || errorCode == 6000111) {
                                    } else {
                                    }
                                })

                            if (imageStream == null) {
//                        addDeviceID();
                            } else {
                                try {
                                    uploadImage(AppUtils.getBytes(imageStream))
                                } catch (e: IOException) {
                                    e.printStackTrace()
                                }
                            }
                        } else {
                            dialogProfile?.hideLoading()
                            App.makeToast(signin!!.message)
                        }
                    }
                } else {
                    // Handle the case where responseBody is null
                    // Log an error, display a user-friendly message, etc.
                }

            }

            override fun onFailure(call: Call<SignInResponse?>, t: Throwable) {
                call.cancel()
                dialogProfile?.hideLoading()
            }
        })
    }


    private fun updateGems(referalCode: String) {
        Log.e(TAG, "updateGems_referalcode: $referalCode")
        val call: Call<ReferFriendResponse> = api.updateReferal(referalCode)
        call.enqueue(object : Callback<ReferFriendResponse> {
            override fun onResponse(call: Call<ReferFriendResponse>, response: Response<ReferFriendResponse>) {
                if (response.body()!!.status == Constants.TAG_TRUE) {
                    SharedPref.putString(SharedPref.REFERAL_CODE, "")
                    SharedPref.putBoolean("referral_sent", true)
                }
            }

            override fun onFailure(call: Call<ReferFriendResponse>, t: Throwable) {
            }
        })
    }

    private fun uploadImage(imageBytes: ByteArray) {
        val requestFile = imageBytes.toRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData(Constants.TAG_PROFILE_IMAGE, "image.jpg", requestFile)
        val userId = GetSet.getUserId().toRequestBody("multipart/form-data".toMediaTypeOrNull())

        val apiInterface = ApiClient.getUploadClient().create(ApiInterface::class.java)
        val call = apiInterface.uploadProfileImage(body, userId)

        call.enqueue(object : Callback<Map<String, String>> {
            override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                val data = response.body()
                if (data?.get(Constants.TAG_STATUS) == Constants.TAG_TRUE) {
                    GetSet.setUserImage(data[Constants.TAG_USER_IMAGE] ?: "")
                    SharedPref.putString(Constants.TAG_USER_IMAGE, data[Constants.TAG_USER_IMAGE] ?: "")

                    dialogProfileImage?.hideLoading()
                    dialogProfile?.apply {
                        hideLoading()
                        // dismiss()
                    }

                    getUserProfile(GetSet.getUserId())
                    showInterest("uploadImage")

                } else if (data?.get(Constants.TAG_STATUS) == Constants.TAG_REJECTED) {
                    dialogProfileImage?.hideLoading()
                    dialogProfile?.dismiss()
                    App.makeToast(data[Constants.TAG_MESSAGE] ?: "")

                } else {
                    App.makeToast(data?.get(Constants.TAG_MESSAGE) ?: "")
                    dialogProfileImage?.hideLoading()
                }
            }

            override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                dialogProfileImage?.hideLoading()
                Timber.e("uploadImage: %s", t.message)
                call.cancel()
            }
        })
    }


    private fun showInterest(from:String = "1") {
        Log.e(TAG, "showInterest: ::::::$from")
        if(interestDialog!=null && interestDialog?.dialog?.isShowing == true && interestDialog?.isAdded == true){
            interestDialog?.dismiss()
        }

        interestDialog = DialogInterest()
            .apply {
                contxt?.let{cont->
                   fragManager?.let { fm->

                       setContext(cont as FragmentActivity)
                       setFrom(Constants.TAG_SIGNUP)
                       isCancelable = false
                       setCallBack(OnOkClickListener { o, from ->
                           goToMain("interest")
                           /*  startActivity(
                                 Intent(
                                     requireContext(),
                                     MainActivity::class.java
                                 )
                             )*/
                           dialogProfile?.dismiss()
                           dialogProfileImage?.dismiss()
                           interestDialog?.dismiss()
                       })

                      if(!isVisible) {
                          show(fm, "DialogInterest")
                      }
                   }
                }

            }
    }

    private fun getUserProfile(userId: String) {
        if (NetworkReceiver.isConnected()) {
            if (GetSet.getUserId() != null) {
                val request = ProfileRequest()
                request.userId = userId
                request.profileId = userId
                val call: Call<ProfileResponse> = api.getProfile(request)
                call.enqueue(object : Callback<ProfileResponse?> {
                    override fun onResponse(
                        call: Call<ProfileResponse?>,
                        response: Response<ProfileResponse?>
                    ) {
                        try {
                            Log.e("Profile Response", Gson().toJson(response.body()))
                            val profile = response.body()
                            if (profile != null && profile.status == Constants.TAG_TRUE) {
                                GetSet.setUserId(profile.userId)
                                GetSet.setName(profile.name)
                                GetSet.setUser_name_updated_on(profile.user_name_updated_on)
                                GetSet.setTextcolor(profile.text_color)
                                Log.d(
                                    TAG,
                                    "onResponse_textColor: " + profile.text_color
                                )
                                /*GetSet.setUserName(profile.getUserName());*/
                                GetSet.setDob(profile.dob)
                                GetSet.setVerified_user(profile.verified_user)
                                GetSet.setLevel(profile.level)
                                GetSet.setHide_my_level(profile.hide_my_level == "true")
                                GetSet.setLast_gifted_date(profile.last_gifted_date)
                                GetSet.setGender(profile.gender)
                                GetSet.setUserImage(profile.userImage)
                                val textColorValue = if (profile.text_color.isNullOrEmpty()) "0" else profile.text_color
                                GetSet.setTextcolor(textColorValue)
                                /*GetSet.setLocation(profile.getLocation());*/
                                /*GetSet.setLoginId(profile.getLoginId());*/
                                /*GetSet.setPrivacyAge(profile.getPrivacyAge());
                                GetSet.setPrivacyContactMe(profile.getPrivacyContactMe());*/
                                GetSet.setPrivacyContactMe(profile.blockedByMe)

                                GetSet.setAccount_no(profile.account_no)
                                GetSet.setIban_no(profile.iban_no)
                                GetSet.setBank_name(profile.bank_name)
                                GetSet.setBinance_address(profile.binance_address)

                                GetSet.setHide_my_rank_hourly(profile.hide_my_ranking_hour == "true")
                                GetSet.setHide_my_rank_weekly(profile.hide_my_ranking_week == "true")
                                GetSet.setHide_my_rank_daily(profile.hide_my_ranking_daily == "true")

                                GetSet.setAge(profile.age.toString())
                                GetSet.setFollowingCount(profile.followings.toString())
                                GetSet.setFollowersCount(profile.followers.toString())
                                GetSet.setGifts(
                                    if (profile.availableGifts != null) profile.availableGifts.toString()
                                        .toLong() else 0L
                                )
                                GetSet.setGems(if (profile.availableGems != null) profile.availableGems.toFloat() else 0f)

                                GetSet.setShowNotification(profile.showNotification.toString())
                                GetSet.setFollowNotification(profile.followNotification.toString())
                                GetSet.setChatNotification(profile.chatNotification.toString())
                                GetSet.setGiftEarnings(String.format("%.0f", profile.giftEarnings))
                                GetSet.setAvailableGems(profile.availableGems.toString())

                                GetSet.setPremiumMember(profile.premiumMember)
                                GetSet.setPremiumExpiry(profile.premiumExpiryDate)

                                GetSet.setReferalLink(profile.referalLink)
                                GetSet.setCreatedAt(profile.createdAt)
                                GetSet.setBio(profile.bio)
                                GetSet.setHide_my_rank(profile.isHide_my_ranking().toBoolean())


                                GetSet.setEmail(profile.acct_mailid)
                                GetSet.setInstaId(profile.insta_id)
                                GetSet.setFacebookId(profile.facebook_id)
                                // Livza
                                GetSet.setBio(profile.bio)
                                GetSet.setBioLink(profile.bioLink)
                                GetSet.setSnapchatId(profile.snapchatLink)
                                GetSet.setLikes(profile.likes)
                                GetSet.setPostCommand(profile.commentPrivacy)
                                GetSet.setHide_my_rank(profile.isHide_my_ranking() == "true")
                                GetSet.setSendMessage(profile.messagePrivacy)
                                //set_joy_option
                                GetSet.setHide_joy_option(profile.isHide_joy_option)

                                //                                GetSet.setHide_joy_option("true");
                                SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId())
                                /*SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());*/
                                SharedPref.putString(SharedPref.NAME, GetSet.getName())
                                SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName())
                                SharedPref.putString(SharedPref.DOB, GetSet.getDob())
                                SharedPref.putString(SharedPref.AGE, GetSet.getAge())
                                SharedPref.putString(SharedPref.GENDER, GetSet.getGender())
                                SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage())
                                /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                                SharedPref.putString(
                                    SharedPref.FOLLOWINGS_COUNT,
                                    GetSet.getFollowingCount()
                                )
                                SharedPref.putString(
                                    SharedPref.FOLLOWERS_COUNT,
                                    GetSet.getFollowersCount()
                                )
                                SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts())
                                SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems())
                                SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos())
                                SharedPref.putString(
                                    SharedPref.IS_PREMIUM_MEMBER,
                                    GetSet.getPremiumMember()
                                )
                                SharedPref.putString(
                                    SharedPref.PREMIUM_EXPIRY,
                                    GetSet.getPremiumExpiry()
                                )
                                SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge())
                                SharedPref.putString(
                                    SharedPref.PRIVACY_CONTACT_ME,
                                    GetSet.getPrivacyContactMe()
                                )
                                SharedPref.putString(
                                    SharedPref.SHOW_NOTIFICATION,
                                    GetSet.getShowNotification()
                                )
                                SharedPref.putString(
                                    SharedPref.FOLLOW_NOTIFICATION,
                                    GetSet.getFollowNotification()
                                )
                                SharedPref.putString(
                                    SharedPref.CHAT_NOTIFICATION,
                                    GetSet.getChatNotification()
                                )
                                SharedPref.putString(
                                    SharedPref.GIFT_EARNINGS,
                                    GetSet.getGiftEarnings()
                                )
                                SharedPref.putString(
                                    SharedPref.REFERAL_LINK,
                                    GetSet.getReferalLink()
                                )
                                SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt())
                                SharedPref.putString(SharedPref.BIO, GetSet.getBio())
                                SharedPref.putString(SharedPref.INTEREST_LIST, profile.interestList)
                                SharedPref.putBoolean(
                                    "hide_my_rank",
                                    profile.isHide_my_ranking() == "true"
                                )


                                SharedPref.putString(
                                    SharedPref.POST_COMMAND,
                                    GetSet.getPostCommand()
                                )
                                SharedPref.putString(
                                    SharedPref.SEND_MESSAGE,
                                    GetSet.getSendMessage()
                                )


                                if (GetSet.getPremiumMember() != null && GetSet.getPremiumMember() != Constants.TAG_TRUE) {
                                    AppUtils.filterLocation = ArrayList()
                                }
/*
                                *//*Message Event*//*
                                if (chatFragment != null) {
//                                    EventBus.getDefault().postSticky(GetSet.getUserId());
                                }

                                *//*New Streams Event*//*
                                if (homeFragment != null) {
                                    *//*NewStreamEvent event = new NewStreamEvent();
                                event.setHasNewStreams(profile.hasUnReadBroadcasts());
                                EventBus.getDefault().postSticky(event);*//*
                                }

                                *//*Profile Update Event*//*
                                if (profileFragment != null) {
                                    val profileEvent = GetProfileEvent()
                                    profileEvent.profileResponse = profile
                                    EventBus.getDefault().postSticky(profileEvent)
                                }

                                customGameView.setVisibility(MainActivity.setGameViewVisibility(true))*/
                            }
                        } catch (e: NullPointerException) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<ProfileResponse?>, t: Throwable) {
                    }
                })
            }
        } else {
//            App.makeToast(getString(R.string.no_internet_connection));
        }
    }


    private fun signInZEGOSDK(userId:String,userName:String,callback:ZEGOSDKCallBack) {
       //Aug4
        if (userId.isNotBlank()) {
            ZEGOSDKManager.getInstance().connectUser(userId, userName, callback)
        }
    }

    private fun showLoading(){
        TransparentProgressDialog.showProgressDialog(requireActivity())
    }

    private fun hideLoading(){
        TransparentProgressDialog.hideProgress()
    }

}