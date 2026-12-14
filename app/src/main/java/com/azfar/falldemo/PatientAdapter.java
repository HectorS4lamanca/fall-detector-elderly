package com.azfar.falldemo;

import android.content.Context;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager.widget.PagerAdapter;

import com.bumptech.glide.Glide;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.List;

public class PatientAdapter extends PagerAdapter {
    private List<Patient> patients;
    private Context context;
    private FirebaseStorage storage;

    public PatientAdapter(Context context, List<Patient> patients) {
        this.context = context;
        this.patients = patients;
        this.storage = FirebaseStorage.getInstance();
    }

    @Override
    public int getCount() {
        return patients.size();
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.activity_card_view, container, false);


        ImageView patientImage = view.findViewById(R.id.imgPatient);
        TextView fullnameTextView = view.findViewById(R.id.txtFullname);
        TextView diseaseTextView = view.findViewById(R.id.txtDisease);
        TextView ageTextView = view.findViewById(R.id.txtAge);
        TextView icNoTextView = view.findViewById(R.id.txtIC);


        Patient patient = patients.get(position);


        loadPatientImage(patient.getImageUrl(), patientImage);


        fullnameTextView.setText(patient.getFullName());
        diseaseTextView.setText(patient.getDisease());
        ageTextView.setText(patient.getAge());
        icNoTextView.setText(patient.getIcNo());

        container.addView(view);
        return view;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }

    public void setPatients(List<Patient> patients) {
        this.patients = patients;
    }

    @Override
    public int getItemPosition(@NonNull Object object) {

        return super.getItemPosition(object);
    }

    @Override
    public void finishUpdate(@NonNull ViewGroup container) {

        super.finishUpdate(container);
    }

    @NonNull
    @Override
    public Parcelable saveState() {

        return super.saveState();
    }

    @Override
    public void restoreState(@Nullable Parcelable state, @Nullable ClassLoader loader) {

        super.restoreState(state, loader);
    }


    private void loadPatientImage(String ImageUrl, ImageView imageView) {
        if (ImageUrl != null && !ImageUrl.isEmpty()) {
            Glide.with(context)
                    .load(ImageUrl)
                    .into(imageView);
        } else {

        }
    }

}
