package com.moviebooking.movie_booking.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.MimeMessageHelper;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendWelcomeEmail(String email, String name) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject("Welcome to Movie Booking");

        message.setText(
                "Hello " + name + ",\n\n" +
                "Welcome to our Movie Booking platform.\n\n" +
                "Your registration was successful.\n" +
                "You can now browse movies and book tickets.\n\n" +
                "Thank you!"
        );

        mailSender.send(message);
    }
    
    public void sendTicketEmail(
            String email,
            String name,
            byte[] pdf,
            Long bookingId) {

        try {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail, "Movie Booking");
            helper.setTo(email);

            helper.setSubject(
                    "Your Movie Ticket - Booking #" + bookingId
            );

            helper.setText(
                    "Hello " + name + ",\n\n" +
                    "Your movie booking is confirmed.\n" +
                    "Your ticket is attached as a PDF.\n\n" +
                    "Enjoy your movie!"
            );

            helper.addAttachment(
                    "Movie-Ticket-" + bookingId + ".pdf",
                    new ByteArrayResource(pdf)
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to send ticket email", e
            );
        }
    }
    
    public void sendVerificationOtp(String email, String otp) {

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(email);
            helper.setSubject("Your Movie Booking Verification Code");

            String plainText =
                    "Hello,\n\n" +
                    "Thank you for registering with Movie Booking.\n\n" +
                    "Your verification OTP is: " + otp + "\n\n" +
                    "This code expires in 5 minutes.\n" +
                    "Do not share this code with anyone.\n\n" +
                    "If you did not request this code, ignore this email.\n\n" +
                    "Regards,\nMovie Booking Team";

            String html = """
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>Verify Your Email</title>
                    </head>

                    <body style="margin:0;padding:0;background:#f3f4f6;font-family:Arial,Helvetica,sans-serif;color:#172033;">

                    <table width="100%" cellpadding="0" cellspacing="0" border="0"
                           style="background:#f3f4f6;padding:35px 12px;">

                        <tr>
                            <td align="center">

                                <table width="100%" cellpadding="0" cellspacing="0" border="0"
                                       style="max-width:520px;background:#ffffff;border-radius:18px;overflow:hidden;">

                                    <!-- Header -->
                                    <tr>
                                        <td style="background:#171923;padding:30px;text-align:center;">

                                            <div style="font-size:13px;font-weight:bold;
                                                        letter-spacing:3px;color:#f5b544;">
                                                MOVIE BOOKING
                                            </div>

                                            <h1 style="margin:15px 0 0;color:#ffffff;
                                                       font-size:25px;">
                                                Verify Your Email
                                            </h1>

                                        </td>
                                    </tr>

                                    <!-- Body -->
                                    <tr>
                                        <td style="padding:32px;">

                                            <p style="font-size:16px;margin:0 0 15px;">
                                                Hello,
                                            </p>

                                            <p style="font-size:15px;line-height:25px;
                                                      color:#596174;margin:0 0 25px;">
                                                Thank you for registering with Movie Booking.
                                                Use the verification code below to confirm
                                                your email address.
                                            </p>

                                            <!-- OTP Box -->
                                            <div style="background:#fff8e8;
                                                        border:1px solid #f5dfad;
                                                        border-radius:12px;
                                                        padding:25px 12px;
                                                        text-align:center;">

                                                <p style="font-size:11px;
                                                          letter-spacing:2px;
                                                          color:#8a641e;
                                                          font-weight:bold;
                                                          margin:0;">
                                                    YOUR VERIFICATION CODE
                                                </p>

                                                <h1 style="font-size:36px;
                                                           letter-spacing:9px;
                                                           color:#171923;
                                                           margin:15px 0 5px;">
                                                    """ + otp + """
                                                </h1>

                                            </div>

                                            <p style="text-align:center;
                                                      color:#596174;
                                                      font-size:13px;
                                                      margin-top:20px;">
                                                This OTP expires in
                                                <strong style="color:#172033;">
                                                    5 minutes
                                                </strong>.
                                            </p>

                                            <!-- Security Notice -->
                                            <div style="background:#f8fafc;
                                                        border-radius:10px;
                                                        padding:16px;
                                                        margin-top:25px;
                                                        font-size:13px;
                                                        line-height:22px;
                                                        color:#596174;">

                                                <strong style="color:#172033;">
                                                    Security Notice
                                                </strong>

                                                <br>

                                                Never share this OTP with anyone.
                                                Our team will never ask you for your
                                                verification code.

                                            </div>

                                            <p style="font-size:13px;
                                                      line-height:22px;
                                                      color:#7b8495;
                                                      margin-top:25px;">
                                                If you did not request this code,
                                                please ignore this email.
                                            </p>

                                            <p style="font-size:14px;
                                                      line-height:22px;
                                                      color:#596174;
                                                      margin-top:25px;">
                                                Regards,<br>
                                                <strong style="color:#172033;">
                                                    Movie Booking Team
                                                </strong>
                                            </p>

                                        </td>
                                    </tr>

                                    <!-- Footer -->
                                    <tr>
                                        <td style="background:#f8fafc;
                                                   padding:20px;
                                                   text-align:center;
                                                   font-size:11px;
                                                   color:#8b93a3;">

                                            © Movie Booking. All rights reserved.

                                        </td>
                                    </tr>

                                </table>

                            </td>
                        </tr>

                    </table>

                    </body>
                    </html>
                    """;

            helper.setText(plainText, html);

            mailSender.send(message);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to send verification OTP email", e
            );
        }
    }
}