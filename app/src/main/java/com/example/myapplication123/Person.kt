package com.example.myapplication123

import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.DrawableRes

data class Person(
    val id: Int,
    val name: String,
    val age: Int,
    val profession: String,
    val bio: String,
    @param:DrawableRes val photoRes: Int,
    val isFavorite: Boolean = false
) : Parcelable {
    private constructor(parcel: Parcel) : this(
        id = parcel.readInt(),
        name = parcel.readString().orEmpty(),
        age = parcel.readInt(),
        profession = parcel.readString().orEmpty(),
        bio = parcel.readString().orEmpty(),
        photoRes = parcel.readInt(),
        isFavorite = parcel.readInt() == 1
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeString(name)
        parcel.writeInt(age)
        parcel.writeString(profession)
        parcel.writeString(bio)
        parcel.writeInt(photoRes)
        parcel.writeInt(if (isFavorite) 1 else 0)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<Person> {
        override fun createFromParcel(parcel: Parcel): Person = Person(parcel)
        override fun newArray(size: Int): Array<Person?> = arrayOfNulls(size)
    }
}
