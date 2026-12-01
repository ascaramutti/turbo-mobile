package com.turbo.mobile.ui.driver.fragments;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.DialogFragment;

import com.turbo.mobile.AppContainer;
import com.turbo.mobile.R;
import com.turbo.mobile.TurboApp;
import com.turbo.mobile.data.model.DocumentType;
import com.turbo.mobile.data.model.Result;
import com.turbo.mobile.databinding.DialogUploadDocumentBinding;
import com.turbo.mobile.ui.DisplayFormat;
import com.turbo.mobile.ui.ScreenSetup;
import com.turbo.mobile.ui.driver.MyDocumentsActivity;
import com.turbo.mobile.ui.driver.viewmodels.MyDocumentsViewModel;
import com.turbo.mobile.util.ImageStorage;

import java.io.IOException;
import java.util.Calendar;

public class UploadDocumentDialogFragment extends DialogFragment {

    public static final String ARG_DOCUMENT_TYPE = "document_type";

    private static final int YEARS_AHEAD = 10;

    private DialogUploadDocumentBinding binding;
    private MyDocumentsViewModel viewModel;
    private ImageStorage imageStorage;
    private DocumentType documentType;
    private long expiryDate;
    private Uri cameraUri;

    private final ActivityResultLauncher<Uri> takePhoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), photoTaken -> {
                if (photoTaken) {
                    upload(cameraUri);
                }
            });

    private final ActivityResultLauncher<String> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    upload(uri);
                }
            });

    public UploadDocumentDialogFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DialogUploadDocumentBinding.inflate(inflater, container, false);

        AppContainer appContainer = ((TurboApp) requireActivity().getApplication()).getContainer();
        viewModel = new MyDocumentsViewModel(appContainer.documentRepository, appContainer.sessionManager);
        imageStorage = appContainer.imageStorage;

        documentType = DocumentType.valueOf(requireArguments().getString(ARG_DOCUMENT_TYPE));
        if (documentType == DocumentType.DRIVERS_LICENSE) {
            binding.uploadTitle.setText(R.string.my_documents_upload_license);
        } else {
            binding.uploadTitle.setText(R.string.my_documents_upload_study_permit);
        }

        setUpExpiryDate();
        binding.takePhoto.setOnClickListener(view -> openCamera());
        binding.chooseFromGallery.setOnClickListener(view -> pickPhoto.launch("image/*"));

        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        requireDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        requireDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setUpExpiryDate() {
        Calendar today = Calendar.getInstance();
        expiryDate = viewModel.getExpiryDate(today.get(Calendar.YEAR) + 1, today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
        binding.expiryDate.setText(DisplayFormat.fullDate(expiryDate));
        binding.expiryDate.setOnClickListener(view -> showExpiryPicker());
    }

    private void showExpiryPicker() {
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        Calendar lastDay = Calendar.getInstance();
        lastDay.add(Calendar.YEAR, YEARS_AHEAD);
        ScreenSetup.showDatePicker(requireContext(), expiryDate, tomorrow.getTimeInMillis(), lastDay.getTimeInMillis(), day -> {
            expiryDate = day;
            binding.expiryDate.setText(DisplayFormat.fullDate(day));
        });
    }

    private void openCamera() {
        binding.errorBanner.setVisibility(View.GONE);
        try {
            cameraUri = imageStorage.createCameraUri();
            takePhoto.launch(cameraUri);
        } catch (IOException exception) {
            binding.errorBanner.setText(R.string.my_documents_error_file);
            binding.errorBanner.setVisibility(View.VISIBLE);
        }
    }

    private void upload(Uri image) {
        binding.errorBanner.setVisibility(View.GONE);
        Result<Void> result = viewModel.upload(documentType, image, expiryDate);
        if (result instanceof Result.Error) {
            binding.errorBanner.setText(viewModel.getErrorMessage(((Result.Error<Void>) result).code));
            binding.errorBanner.setVisibility(View.VISIBLE);
            return;
        }
        ((MyDocumentsActivity) requireActivity()).documentUploaded(documentType);
        dismiss();
    }
}
