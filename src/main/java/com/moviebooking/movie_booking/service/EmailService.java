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
                new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail, "MovieBooking");
        helper.setTo(email);

        helper.setSubject(
                "🎬 Booking Confirmed! Your Movie Night Awaits | MovieBooking"
        );

        String html = """
            <!DOCTYPE html>
            <html>
            <body style="margin:0;padding:30px 10px;background:#f3f4f6;
                         font-family:Arial,sans-serif;color:#171923;">

              <table width="100%" cellpadding="0" cellspacing="0"
                     style="max-width:600px;margin:auto;background:#ffffff;
                            border-radius:16px;overflow:hidden;">

                <tr>
                  <td style="background:#171923;padding:35px 30px;">
                    <h2 style="color:#f5b544;letter-spacing:3px;
                               margin:0;">MOVIEBOOKING</h2>

                    <p style="color:#4ade80;font-size:12px;
                              font-weight:bold;margin-top:25px;">
                      ✓ BOOKING CONFIRMED
                    </p>

                    <h1 style="color:white;font-size:29px;
                               margin:12px 0;">
                      You're going to the movies!
                    </h1>

                    <p style="color:#d1d5db;line-height:24px;">
                      Your seats are secured. Get ready for
                      an unforgettable experience.
                    </p>
                  </td>
                </tr>

                <tr>
                  <td style="padding:32px 30px;">

                    <h2 style="font-size:21px;">
                      Hello %s,
                    </h2>

                    <p style="color:#64748b;line-height:25px;">
                      Your booking has been successfully confirmed.
                      We've attached your official movie ticket
                      as a PDF.
                    </p>

                    <table width="100%" cellpadding="0"
                           cellspacing="0"
                           style="background:#f8fafc;border:1px solid #e5e7eb;
                                  border-radius:12px;margin:25px 0;">

                      <tr>
                        <td style="padding:20px;">
                          <p style="color:#64748b;font-size:11px;
                                    letter-spacing:1px;margin:0;">
                            BOOKING REFERENCE
                          </p>

                          <h2 style="margin:8px 0;color:#171923;">
                            #%d
                          </h2>

                          <span style="color:#16a34a;font-weight:bold;
                                       font-size:13px;">
                            CONFIRMED
                          </span>
                        </td>
                      </tr>
                    </table>

                    <h3 style="font-size:16px;">
                      Your ticket is attached
                    </h3>

                    <p style="background:#fff1f2;padding:16px;
                              border-radius:10px;color:#be123c;
                              font-size:14px;">
                      📎 Movie-Ticket-%d.pdf
                    </p>

                    <p style="font-size:13px;color:#64748b;
                              line-height:23px;">
                      Please present your PDF ticket at the
                      theatre entrance.
                    </p>

                    <p style="margin-top:30px;font-weight:bold;">
                      Enjoy the show! 🍿
                    </p>

                    <p style="color:#64748b;font-size:13px;">
                      Thank you for choosing MovieBooking.
                    </p>

                  </td>
                </tr>

                <tr>
                  <td style="background:#171923;padding:24px;
                             text-align:center;">
                    <h3 style="color:#f5b544;margin:0;">
                      MOVIEBOOKING
                    </h3>

                    <p style="color:#9ca3af;font-size:11px;
                              margin-bottom:0;">
                      © MovieBooking. All rights reserved.
                    </p>
                  </td>
                </tr>

              </table>
            </body>
            </html>
            """.formatted(name, bookingId, bookingId);

        helper.setText(
                "Hello " + name +
                ", your booking #" + bookingId +
                " is confirmed. Your PDF ticket is attached.",
                html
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