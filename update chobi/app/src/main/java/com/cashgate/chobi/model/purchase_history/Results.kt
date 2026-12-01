package com.cashgate.chobi.model.purchase_history

import android.os.Parcel
import android.os.Parcelable
import com.google.gson.annotations.SerializedName


data class Results (

  @SerializedName("transaction_amount"  ) var transactionAmount  : String? = null,
  @SerializedName("transaction_message" ) var transactionMessage : String? = null,
  @SerializedName("transaction_on"      ) var transactionOn      : String? = null,
  @SerializedName("invoice_id"      ) var invoice_id      : String? = null,
  @SerializedName("payment_method"      ) var payment_method      : String? = null,
  @SerializedName("status"      ) var status      : String? = null,
  @SerializedName("invoice_url"      ) var invoice_url      : String? = null,

): Parcelable {
  constructor(parcel: Parcel) : this(
    parcel.readString(),
    parcel.readString(),
    parcel.readString(),
    parcel.readString(),
    parcel.readString(),
    parcel.readString(),
    parcel.readString(),
  ) {
  }

  override fun describeContents(): Int {
    return 0
  }

  override fun writeToParcel(dest: Parcel, flags: Int) {
    dest.writeString(transactionAmount)
    dest.writeString(transactionMessage)
    dest.writeString(transactionOn)
    dest.writeString(invoice_id)
    dest.writeString(payment_method)
    dest.writeString(status)
    dest.writeString(invoice_url)
  }

  companion object CREATOR : Parcelable.Creator<Results> {
    override fun createFromParcel(parcel: Parcel): Results {
      return Results(parcel)
    }

    override fun newArray(size: Int): Array<Results?> {
      return arrayOfNulls(size)
    }
  }
}