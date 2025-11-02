package com.triage.company.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import com.triage.company.entities.Patient;
import com.triage.company.repository.PatientRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/qr")
public class QRCodeController {

    private final PatientRepository patientRepository;

    public QRCodeController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @GetMapping(value = "/{id}", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generateQr(@PathVariable Long id) throws WriterException, IOException {
        Optional<Patient> patientOpt = patientRepository.findById(id);
        if (patientOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Patient patient = patientOpt.get();

        String qrContent = "Patient: " + patient.getName() +
                " | Age: " + patient.getAge() +
                " | Sex: " + patient.getSex() +
                " | Triage: " + patient.getTriage() +
                " | Location: " + patient.getGpsLat() + "," + patient.getGpsLng();

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        var bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, 200, 200);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", baos);

        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(baos.toByteArray());
    }
}
