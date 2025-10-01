package Doancanhan;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.io.*;
import java.util.*;
import java.util.List;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;

public class BadmintonCourtManagement extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JButton btnAdd, btnDelete, btnEdit, btnRefresh, btnExport, btnCheckEmpty;

    private static final int PRICE_PER_HOUR = 50000;  // 50k/h
    private static final int PRICE_WATER = 10000;     // 10k/chai
    private static final int TOTAL_COURTS = 5;        // tổng số sân

    private final List<Booking> bookings = new ArrayList<>();

    public BadmintonCourtManagement() {
        setTitle("HỆ THỐNG QUẢN LÝ SÂN CẦU LÔNG");
        setSize(1000, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {
            "Id", "Tên khách", "Số sân", "Giờ bắt đầu", "Giờ kết thúc",
            "Số giờ", "Tiền sân", "Số chai nước", "Tiền nước", "Tổng tiền"
        };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // không cho sửa trực tiếp trong bảng
            }
        };
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        btnAdd = new JButton("Đặt sân");
        btnDelete = new JButton("Xoá");
        btnEdit = new JButton("Sửa");
        btnRefresh = new JButton("Làm mới");
        btnExport = new JButton("Xuất file");
        btnCheckEmpty = new JButton("Sân trống");

        JPanel panelButtons = new JPanel();
        panelButtons.add(btnAdd);
        panelButtons.add(btnDelete);
        panelButtons.add(btnEdit);
        panelButtons.add(btnRefresh);
        panelButtons.add(btnExport);
        panelButtons.add(btnCheckEmpty);

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ SÂN CẦU LÔNG", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        add(lblTitle, BorderLayout.NORTH);

        add(scrollPane, BorderLayout.CENTER);
        add(panelButtons, BorderLayout.SOUTH);

        // gắn sự kiện
        btnAdd.addActionListener(e -> addBooking());
        btnDelete.addActionListener(e -> deleteBooking());
        btnEdit.addActionListener(e -> editBooking());
        btnRefresh.addActionListener(e -> refreshTable());
        btnExport.addActionListener(e -> exportToFile());
        btnCheckEmpty.addActionListener(e -> checkEmptyCourts());
    }

    // --- THÊM ĐẶT SÂN ---
    private void addBooking() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField courtField = new JTextField();
        JTextField startField = new JTextField();
        JTextField endField = new JTextField();
        JTextField waterField = new JTextField("0");

        Object[] fields = {
            "Id:", idField,
            "Tên khách:", nameField,
            "Số sân:", courtField,
            "Giờ bắt đầu (0-24):", startField,
            "Giờ kết thúc (0-24):", endField,
            "Số chai nước:", waterField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Đặt sân", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String id = idField.getText().trim();
                if (id.isEmpty()) throw new Exception("Id không được để trống!");

                // kiểm tra trùng ID
                for (Booking b : bookings) {
                    if (b.id.equals(id)) {
                        throw new Exception("Id này đã tồn tại!");
                    }
                }

                int start = Integer.parseInt(startField.getText());
                int end = Integer.parseInt(endField.getText());
                int court = Integer.parseInt(courtField.getText());
                int waters = Integer.parseInt(waterField.getText());

                if (start < 0 || end > 24) {
                    throw new Exception("Giờ phải trong khoảng 0–24!");
                }
                if (start >= end) {
                    throw new Exception("Giờ kết thúc phải sau giờ bắt đầu!");
                }
                if (waters < 0) {
                    throw new Exception("Số chai nước không hợp lệ!");
                }
                if (court < 1 || court > TOTAL_COURTS) {
                    throw new Exception("Số sân không hợp lệ!");
                }

                // kiểm tra trùng lịch
                for (Booking b : bookings) {
                    if (b.court == court && !(end <= b.start || start >= b.end)) {
                        throw new Exception("Sân này đã có người đặt trong khoảng giờ đó!");
                    }
                }

                Booking booking = new Booking(id, nameField.getText(), court, start, end, waters);
                bookings.add(booking);
                model.addRow(booking.toRow());

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi nhập dữ liệu: " + ex.getMessage());
            }
        }
    }

    // --- XOÁ ---
    private void deleteBooking() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            bookings.remove(row);
            model.removeRow(row);
        } else {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng để xoá.");
        }
    }

    // --- SỬA ---
    private void editBooking() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            Booking b = bookings.get(row);

            JTextField idField = new JTextField(b.id);
            JTextField nameField = new JTextField(b.name);
            JTextField courtField = new JTextField(String.valueOf(b.court));
            JTextField startField = new JTextField(String.valueOf(b.start));
            JTextField endField = new JTextField(String.valueOf(b.end));
            JTextField waterField = new JTextField(String.valueOf(b.water));

            Object[] fields = {
                "Id:", idField,
                "Tên khách:", nameField,
                "Số sân:", courtField,
                "Giờ bắt đầu (0-24):", startField,
                "Giờ kết thúc (0-24):", endField,
                "Số chai nước:", waterField
            };

            int option = JOptionPane.showConfirmDialog(this, fields, "Sửa thông tin", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    int start = Integer.parseInt(startField.getText());
                    int end = Integer.parseInt(endField.getText());
                    int court = Integer.parseInt(courtField.getText());
                    int waters = Integer.parseInt(waterField.getText());

                    if (start < 0 || end > 24) throw new Exception("Giờ phải trong khoảng 0–24!");
                    if (start >= end) throw new Exception("Giờ kết thúc phải sau giờ bắt đầu!");
                    if (waters < 0) throw new Exception("Số chai nước không hợp lệ!");
                    if (court < 1 || court > TOTAL_COURTS) throw new Exception("Số sân không hợp lệ!");

                    // kiểm tra trùng lịch (trừ chính booking này)
                    for (int i = 0; i < bookings.size(); i++) {
                        if (i == row) continue;
                        Booking other = bookings.get(i);
                        if (other.court == court && !(end <= other.start || start >= other.end)) {
                            throw new Exception("Sân này đã có người đặt trong khoảng giờ đó!");
                        }
                    }

                    b.update(idField.getText(), nameField.getText(), court, start, end, waters);
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        model.setValueAt(b.toRow()[col], row, col);
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi nhập dữ liệu: " + ex.getMessage());
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng để sửa.");
        }
    }

    // --- LÀM MỚI ---
    private void refreshTable() {
        model.setRowCount(0);
        for (Booking b : bookings) {
            model.addRow(b.toRow());
        }
    }

    // --- XUẤT FILE ---
    private void exportToFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("badminton_booking.csv"));
        int option = chooser.showSaveDialog(this);

        if (option == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(file)) {
                // ghi header
                pw.println("Id,Tên khách,Số sân,Giờ bắt đầu,Giờ kết thúc,Số giờ,Tiền sân,Số chai nước,Tiền nước,Tổng tiền");
                for (Booking b : bookings) {
                    pw.println(b.toCSV());
                }
                JOptionPane.showMessageDialog(this, "Xuất file thành công: " + file.getAbsolutePath());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + e.getMessage());
            }
        }
    }

    // --- KIỂM TRA SÂN TRỐNG ---
    private void checkEmptyCourts() {
        JTextField startField = new JTextField();
        JTextField endField = new JTextField();
        Object[] fields = {
            "Giờ bắt đầu (0-24):", startField,
            "Giờ kết thúc (0-24):", endField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Kiểm tra sân trống", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                int start = Integer.parseInt(startField.getText());
                int end = Integer.parseInt(endField.getText());

                if (start < 0 || end > 24 || start >= end) {
                    throw new Exception("Khoảng giờ không hợp lệ!");
                }

                Set<Integer> busy = new HashSet<>();
                for (Booking b : bookings) {
                    if (!(end <= b.start || start >= b.end)) {
                        busy.add(b.court);
                    }
                }

                StringBuilder sb = new StringBuilder();
                for (int i = 1; i <= TOTAL_COURTS; i++) {
                    if (!busy.contains(i)) {
                        sb.append(i).append(" ");
                    }
                }
                if (sb.length() == 0) {
                    JOptionPane.showMessageDialog(this, "Không có sân trống trong khoảng giờ này!");
                } else {
                    JOptionPane.showMessageDialog(this, "Sân trống: " + sb.toString());
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BadmintonCourtManagement().setVisible(true));
    }

    // --- LỚP BOOKING ---
    static class Booking {
        String id, name;
        int court, start, end, hours, water;
        int moneyCourt, moneyWater, total;

        Booking(String id, String name, int court, int start, int end, int water) {
            update(id, name, court, start, end, water);
        }

        void update(String id, String name, int court, int start, int end, int water) {
            this.id = id;
            this.name = name;
            this.court = court;
            this.start = start;
            this.end = end;
            this.water = water;

            this.hours = end - start;
            this.moneyCourt = this.hours * PRICE_PER_HOUR;
            this.moneyWater = this.water * PRICE_WATER;
            this.total = this.moneyCourt + this.moneyWater;
        }

        Object[] toRow() {
            return new Object[]{id, name, court, start, end, hours, moneyCourt, water, moneyWater, total};
        }

        String toCSV() {
            return String.join(",",
                    id, name, String.valueOf(court),
                    String.valueOf(start), String.valueOf(end),
                    String.valueOf(hours), String.valueOf(moneyCourt),
                    String.valueOf(water), String.valueOf(moneyWater),
                    String.valueOf(total));
        }
    }
}
