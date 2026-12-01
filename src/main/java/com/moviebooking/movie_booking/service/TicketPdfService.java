package com.moviebooking.movie_booking.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfWriter;
import com.moviebooking.movie_booking.model.Booking;

@Service
public class TicketPdfService {

    /* ---------------------------------------------------------------- palette */

    private static final Color PAGE_BG    = new Color(241, 238, 232);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color STUB_BG    = new Color(248, 246, 241);
    private static final Color HERO_BG    = new Color(17, 17, 23);
    private static final Color INK        = new Color(22, 22, 28);
    private static final Color MUTED      = new Color(128, 126, 136);
    private static final Color HAIRLINE   = new Color(229, 225, 217);
    private static final Color PERF       = new Color(200, 194, 182);
    private static final Color GOLD       = new Color(190, 152, 82);
    private static final Color GOLD_DEEP  = new Color(138, 104, 42);
    private static final Color GOLD_SOFT  = new Color(250, 245, 232);
    private static final Color HERO_MUTED = new Color(150, 148, 160);
    private static final Color HERO_LINE  = new Color(45, 45, 56);

    /* ------------------------------------------- geometry (A4, in points) */

    private static final float PAGE_W      = 595f;
    private static final float PAGE_H      = 842f;
    private static final float CARD_X      = 40f;
    private static final float CARD_Y      = 40f;
    private static final float CARD_W      = 515f;
    private static final float CARD_H      = 762f;
    private static final float CARD_R      = 18f;
    private static final float CARD_TOP    = CARD_Y + CARD_H;
    private static final float CARD_RIGHT  = CARD_X + CARD_W;
    private static final float CARD_CX     = CARD_X + CARD_W / 2f;

    private static final float HERO_BOTTOM = 540f;
    private static final float PERF_Y      = 300f;
    private static final float LEFT        = 78f;
    private static final float RIGHT       = 517f;
    private static final float INNER_W     = RIGHT - LEFT;

    /* ---------------------------------------------------------------- type */

    private static final Font BRAND_FONT   = new Font(Font.HELVETICA, 9f, Font.BOLD, GOLD);
    private static final Font TAG_FONT     = new Font(Font.HELVETICA, 7.5f, Font.BOLD, HERO_MUTED);
    private static final Font TITLE_FONT   = new Font(Font.TIMES_ROMAN, 32f, Font.BOLD, Color.WHITE);
    private static final Font GENRE_FONT   = new Font(Font.HELVETICA, 9.5f, Font.NORMAL, HERO_MUTED);
    private static final Font HERO_LABEL   = new Font(Font.HELVETICA, 7f, Font.BOLD, HERO_MUTED);
    private static final Font HERO_VALUE   = new Font(Font.HELVETICA, 12f, Font.BOLD, Color.WHITE);
    private static final Font HEADING_FONT = new Font(Font.TIMES_ROMAN, 20f, Font.BOLD, INK);
    private static final Font PILL_FONT    = new Font(Font.HELVETICA, 7.5f, Font.BOLD, GOLD_DEEP);
    private static final Font META_FONT    = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, MUTED);
    private static final Font LABEL_FONT   = new Font(Font.HELVETICA, 7f, Font.BOLD, MUTED);
    private static final Font VALUE_FONT   = new Font(Font.HELVETICA, 13f, Font.BOLD, INK);
    private static final Font SUB_VALUE    = new Font(Font.HELVETICA, 10.5f, Font.NORMAL, INK);
    private static final Font AMOUNT_FONT  = new Font(Font.TIMES_ROMAN, 24f, Font.BOLD, INK);
    private static final Font NOTE_FONT    = new Font(Font.HELVETICA, 7.5f, Font.NORMAL, MUTED);
    private static final Font THANKS_FONT  = new Font(Font.HELVETICA, 9f, Font.BOLD, INK);

    private static final DateTimeFormatter DATE_FMT  =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FMT  =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter STAMP_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    /* ------------------------------------------------------------ public API */

    public byte[] generateTicket(Booking booking) {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            Document document = new Document(PageSize.A4, 0, 0, 0, 0);
            PdfWriter writer = PdfWriter.getInstance(document, outputStream);
            document.open();

            PdfContentByte cb = writer.getDirectContent();

            drawBackdrop(cb);

            // Everything below is clipped to the rounded ticket shape.
            cb.saveState();
            cb.roundRectangle(CARD_X, CARD_Y, CARD_W, CARD_H, CARD_R);
            cb.clip();
            cb.newPath();

            drawCardSurfaces(cb);
            drawHero(cb, booking);
            drawBody(cb, booking);
            drawStub(cb, booking);

            cb.restoreState();
            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate ticket PDF", e);
        }

        return outputStream.toByteArray();
    }

    /* -------------------------------------------------------------- sections */

    private void drawBackdrop(PdfContentByte cb) {
        fillRect(cb, 0f, 0f, PAGE_W, PAGE_H, PAGE_BG);

        // Soft, layered shadow beneath the card.
        PdfGState soft = new PdfGState();
        soft.setFillOpacity(0.012f);

        cb.saveState();
        cb.setGState(soft);
        cb.setColorFill(new Color(60, 48, 30));
        for (int i = 10; i >= 1; i--) {
            cb.roundRectangle(CARD_X - i, CARD_Y - i - 5f,
                    CARD_W + 2f * i, CARD_H + 2f * i, CARD_R + i);
            cb.fill();
        }
        cb.restoreState();
    }

    private void drawCardSurfaces(PdfContentByte cb) {
        fillRect(cb, CARD_X, CARD_Y, CARD_W, CARD_H, CARD_BG);
        fillRect(cb, CARD_X, CARD_Y, CARD_W, PERF_Y - CARD_Y, STUB_BG);
        fillRect(cb, CARD_X, HERO_BOTTOM, CARD_W, CARD_TOP - HERO_BOTTOM, HERO_BG);
        fillRect(cb, CARD_X, CARD_TOP - 2.5f, CARD_W, 2.5f, GOLD);

        // Ticket notches on both edges at the tear line.
        notch(cb, CARD_X, PERF_Y);
        notch(cb, CARD_RIGHT, PERF_Y);

        // Perforated tear line.
        cb.saveState();
        cb.setColorFill(PERF);
        for (float x = LEFT - 12f; x < RIGHT + 12f; x += 8f) {
            cb.rectangle(x, PERF_Y - 0.6f, 4f, 1.2f);
        }
        cb.fill();
        cb.restoreState();
    }

    private void drawHero(PdfContentByte cb, Booking booking) throws Exception {

        text(cb, "MOVIEBOOKING", BRAND_FONT, LEFT, 764f, Element.ALIGN_LEFT, 2.4f);
        text(cb, "E-TICKET", TAG_FONT, RIGHT, 764f, Element.ALIGN_RIGHT, 1.8f);

        float afterTitle = paragraphBlock(cb,
                safe(booking.getShow().getMovie().getTitle()),
                TITLE_FONT, Element.ALIGN_CENTER, 34f,
                90f, 616f, 505f, 736f);

        hairline(cb, CARD_CX - 18f, CARD_CX + 18f, afterTitle - 12f, GOLD, 1f);

        String meta = joinParts("  \u2022  ",
                booking.getShow().getMovie().getGenre(),
                booking.getShow().getMovie().getLanguage());
        text(cb, meta, GENRE_FONT, CARD_CX, afterTitle - 28f, Element.ALIGN_CENTER, 0.6f);

        // Showtime strip at the foot of the hero.
        hairline(cb, LEFT, RIGHT, 600f, HERO_LINE, 0.8f);

        float c2 = LEFT + 150f;
        float c3 = LEFT + 300f;

        text(cb, "DATE", HERO_LABEL, LEFT, 582f, Element.ALIGN_LEFT, 1.4f);
        text(cb, "TIME", HERO_LABEL, c2, 582f, Element.ALIGN_LEFT, 1.4f);
        text(cb, "SCREEN", HERO_LABEL, c3, 582f, Element.ALIGN_LEFT, 1.4f);

        text(cb, fit(formatDate(booking.getShow().getShowDate()), HERO_VALUE, 136f),
                HERO_VALUE, LEFT, 562f, Element.ALIGN_LEFT, 0f);
        text(cb, fit(formatTime(booking.getShow().getShowTime()), HERO_VALUE, 136f),
                HERO_VALUE, c2, 562f, Element.ALIGN_LEFT, 0f);
        text(cb, fit(safe(booking.getShow().getScreen().getScreenName()), HERO_VALUE, 136f),
                HERO_VALUE, c3, 562f, Element.ALIGN_LEFT, 0f);
    }

    private void drawBody(PdfContentByte cb, Booking booking) throws Exception {

        text(cb, "Booking Confirmed", HEADING_FONT, LEFT, 508f, Element.ALIGN_LEFT, 0f);

        String status = booking.getStatus() == null
                ? "CONFIRMED"
                : booking.getStatus().toUpperCase(Locale.ENGLISH);
        pill(cb, status, RIGHT - 118f, 504f, 118f, 24f);

        text(cb, "Booking Reference  #" + booking.getId(),
                META_FONT, LEFT, 488f, Element.ALIGN_LEFT, 0.2f);
        hairline(cb, LEFT, RIGHT, 472f, HAIRLINE, 0.6f);

        label(cb, "THEATRE", LEFT, 452f);
        text(cb, fit(safe(booking.getShow().getTheatre().getName()), VALUE_FONT, INNER_W),
                VALUE_FONT, LEFT, 432f, Element.ALIGN_LEFT, 0f);
        hairline(cb, LEFT, RIGHT, 414f, HAIRLINE, 0.6f);

        int count = booking.getSeats() == null ? 0 : booking.getSeats().size();
        label(cb, "YOUR SEATS", LEFT, 394f);
        text(cb, count + (count == 1 ? " SEAT" : " SEATS"),
                LABEL_FONT, RIGHT, 394f, Element.ALIGN_RIGHT, 1.3f);

        seatBox(cb, seatNumbers(booking), LEFT, 332f, INNER_W, 44f);
    }

    private void drawStub(PdfContentByte cb, Booking booking) throws Exception {

        float leftWidth = 215f;

        label(cb, "BOOKED BY", LEFT, 262f);
        text(cb, fit(safe(booking.getUser().getName()), VALUE_FONT, leftWidth),
                VALUE_FONT, LEFT, 244f, Element.ALIGN_LEFT, 0f);

        label(cb, "EMAIL", LEFT, 222f);
        text(cb, fit(safe(booking.getUser().getEmail()), SUB_VALUE, leftWidth),
                SUB_VALUE, LEFT, 204f, Element.ALIGN_LEFT, 0f);

        text(cb, "TOTAL PAID", LABEL_FONT, RIGHT, 262f, Element.ALIGN_RIGHT, 1.3f);
        text(cb, String.format(Locale.ENGLISH, "Rs. %.2f", booking.getTotalAmount()),
                AMOUNT_FONT, RIGHT, 232f, Element.ALIGN_RIGHT, 0f);
        text(cb, "Booked on " + formatStamp(booking.getBookingTime()),
                META_FONT, RIGHT, 212f, Element.ALIGN_RIGHT, 0f);

        hairline(cb, LEFT, RIGHT, 190f, HAIRLINE, 0.6f);

        label(cb, "IMPORTANT INFORMATION", LEFT, 172f);
        paragraphBlock(cb,
                "Please carry this ticket when entering the theatre. "
                        + "Your seats are valid only for the movie, date, "
                        + "time and screen mentioned on this ticket.",
                NOTE_FONT, Element.ALIGN_LEFT, 12f,
                LEFT, 124f, RIGHT, 162f);

        text(cb, "Thank you for choosing MovieBooking",
                THANKS_FONT, CARD_CX, 96f, Element.ALIGN_CENTER, 0.2f);
        text(cb, "Enjoy your movie experience.",
                NOTE_FONT, CARD_CX, 82f, Element.ALIGN_CENTER, 0f);
    }

    /* ----------------------------------------------------------- components */

    private void seatBox(PdfContentByte cb, String seats, float x, float y, float w, float h) {
        cb.saveState();
        cb.setColorFill(GOLD_SOFT);
        cb.setColorStroke(GOLD);
        cb.setLineWidth(0.8f);
        cb.roundRectangle(x, y, w, h, 10f);
        cb.fillStroke();
        cb.restoreState();

        float size = 18f;
        while (size > 9f
                && new Chunk(seats, new Font(Font.HELVETICA, size, Font.BOLD, INK))
                        .getWidthPoint() > w - 40f) {
            size -= 1f;
        }

        Font font = new Font(Font.HELVETICA, size, Font.BOLD, INK);
        text(cb, seats, font, x + w / 2f, y + h / 2f - size * 0.36f, Element.ALIGN_CENTER, 0f);
    }

    private void pill(PdfContentByte cb, String value, float x, float y, float w, float h) {
        cb.saveState();
        cb.setColorFill(GOLD_SOFT);
        cb.setColorStroke(GOLD);
        cb.setLineWidth(0.7f);
        cb.roundRectangle(x, y, w, h, h / 2f);
        cb.fillStroke();
        cb.restoreState();

        text(cb, value, PILL_FONT, x + w / 2f, y + h / 2f - 2.7f, Element.ALIGN_CENTER, 1.2f);
    }

    private void notch(PdfContentByte cb, float cx, float cy) {
        cb.setColorFill(PAGE_BG);
        cb.circle(cx, cy, 12f);
        cb.fill();
    }

    private void hairline(PdfContentByte cb, float x1, float x2, float y,
                          Color color, float width) {
        cb.saveState();
        cb.setColorStroke(color);
        cb.setLineWidth(width);
        cb.moveTo(x1, y);
        cb.lineTo(x2, y);
        cb.stroke();
        cb.restoreState();
    }

    private void fillRect(PdfContentByte cb, float x, float y, float w, float h, Color color) {
        cb.setColorFill(color);
        cb.rectangle(x, y, w, h);
        cb.fill();
    }

    private void label(PdfContentByte cb, String value, float x, float y) {
        text(cb, value, LABEL_FONT, x, y, Element.ALIGN_LEFT, 1.3f);
    }

    /**
     * Draws a single line of text at a baseline. Letter spacing is applied
     * when spacing &gt; 0.
     */
    private void text(PdfContentByte cb, String value, Font font,
                      float x, float y, int align, float spacing) {
        Chunk chunk = new Chunk(value, font);
        if (spacing > 0f) {
            chunk.setCharacterSpacing(spacing);
        }
        ColumnText.showTextAligned(cb, align, new Phrase(chunk), x, y, 0f);
    }

    /**
     * Draws wrapped text inside a box and returns the y position where the
     * text ended, so following elements can be placed relative to it.
     */
    private float paragraphBlock(PdfContentByte cb, String value, Font font, int align,
                                 float leading, float llx, float lly, float urx, float ury)
            throws Exception {
        ColumnText ct = new ColumnText(cb);
        ct.setSimpleColumn(llx, lly, urx, ury);

        Paragraph paragraph = new Paragraph(value, font);
        paragraph.setAlignment(align);
        paragraph.setLeading(leading);

        ct.addElement(paragraph);
        ct.go();
        return ct.getYLine();
    }

    /* -------------------------------------------------------------- helpers */

    /** Shrinks nothing, just truncates with an ellipsis if the text is too wide. */
    private String fit(String value, Font font, float maxWidth) {
        String s = safe(value);
        if (new Chunk(s, font).getWidthPoint() <= maxWidth) {
            return s;
        }
        String result = s;
        while (result.length() > 1
                && new Chunk(result + "...", font).getWidthPoint() > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result + "...";
    }

    private String seatNumbers(Booking booking) {
        if (booking.getSeats() == null || booking.getSeats().isEmpty()) {
            return "N/A";
        }
        return booking.getSeats().stream()
                .map(seat -> seat.getSeatNumber())
                .collect(Collectors.joining("   \u2022   "));
    }

    private String joinParts(String separator, String... parts) {
        return Arrays.stream(parts)
                .filter(p -> p != null && !p.trim().isEmpty())
                .collect(Collectors.joining(separator));
    }

    private String formatDate(Object value) {
        if (value instanceof LocalDate) {
            return ((LocalDate) value).format(DATE_FMT);
        }
        if (value instanceof java.sql.Date) {
            return ((java.sql.Date) value).toLocalDate().format(DATE_FMT);
        }
        return value == null ? "N/A" : value.toString();
    }

    private String formatTime(Object value) {
        if (value instanceof LocalTime) {
            return ((LocalTime) value).format(TIME_FMT);
        }
        if (value instanceof java.sql.Time) {
            return ((java.sql.Time) value).toLocalTime().format(TIME_FMT);
        }
        return value == null ? "N/A" : value.toString();
    }

    private String formatStamp(Object value) {
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).format(STAMP_FMT);
        }
        if (value instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) value).toLocalDateTime().format(STAMP_FMT);
        }
        return value == null ? "N/A" : value.toString();
    }

    private String safe(String value) {
        return value == null ? "N/A" : value;
    }
}