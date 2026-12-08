package com.credence.ui.panels;

import com.credence.models.Transaction;
import com.credence.services.TransactionService;
import com.credence.ui.components.DataTable;
import com.credence.ui.components.ResultBanner;
import com.credence.ui.components.SectionCard;
import com.credence.ui.components.SegmentedControl;
import com.credence.ui.components.StyledButton;
import com.credence.ui.components.StyledTextField;
import com.credence.ui.components.UiKit;
import com.credence.utils.Validator;
import java.awt.BorderLayout;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Screen 12: find transactions by account number (linear search)
// or by transaction number (binary search, with the comparison count).
public class FindTransactionPanel extends JPanel implements Refreshable {
    private final TransactionService transactions;
    private final SegmentedControl mode = new SegmentedControl("Account number", "Transaction number");
    private final StyledTextField field = new StyledTextField("Enter a number");
    private final StyledButton button = new StyledButton("Search", StyledButton.Kind.PRIMARY);
    private final JLabel fieldLabel = UiKit.fieldLabel("Account number");
    private final ResultBanner banner = new ResultBanner("Search results will appear here.");
    private final DataTable table = new DataTable("No results yet.",
            "Transaction", "Account", "Type", "Amount", "Status").alignRight(3);

    public FindTransactionPanel(TransactionService transactions) {
        this.transactions = transactions;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));
        mode.setName("findMode");
        field.setName("findField");
        button.setName("findBtn");

        SectionCard card = new SectionCard("Find a transaction", "Choose how to search, then enter the number.");
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        JLabel searchBy = UiKit.fieldLabel("Search by");
        searchBy.setAlignmentX(0f);
        mode.setAlignmentX(0f);
        fieldLabel.setAlignmentX(0f);
        field.setAlignmentX(0f);
        JPanel b = new JPanel(new BorderLayout());
        b.setOpaque(false);
        b.setAlignmentX(0f);
        b.add(button, BorderLayout.WEST);
        col.add(searchBy);
        col.add(javax.swing.Box.createVerticalStrut(6));
        col.add(mode);
        col.add(javax.swing.Box.createVerticalStrut(14));
        col.add(fieldLabel);
        col.add(javax.swing.Box.createVerticalStrut(6));
        col.add(field);
        col.add(javax.swing.Box.createVerticalStrut(14));
        col.add(b);
        card.body().add(col, BorderLayout.NORTH);

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(card, BorderLayout.NORTH);
        top.add(banner, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        SectionCard results = new SectionCard("Results", null);
        results.body().add(table, BorderLayout.CENTER);
        add(results, BorderLayout.CENTER);

        mode.setOnChange(() -> {
            String s = mode.getSelectedIndex() == 0 ? "Account number" : "Transaction number";
            fieldLabel.setText(s.toUpperCase());
            field.setText("");
            table.setRows(new Object[0][]);
            banner.clear();
        });
        button.addActionListener(e -> onSearch());
        field.addActionListener(e -> onSearch());
    }

    private static String status(Transaction t) {
        String s = t.getStatus().name();
        return s.charAt(0) + s.substring(1).toLowerCase();
    }

    private static Object[] row(Transaction t) {
        return new Object[] { "#" + t.getTransactionNo(), t.getAccountNo(), t.getType().toString(),
                UiKit.money(t.getAmount()), status(t) };
    }

    private void onSearch() {
        boolean byAccount = mode.getSelectedIndex() == 0;
        String what = byAccount ? "account number" : "transaction number";
        long no = Validator.parseWholeNumber(field.getText().trim());
        if (no < 0 || no > 999_999_999L) {
            table.setRows(new Object[0][]);
            banner.show(ResultBanner.Kind.ERROR, "Invalid " + what, "Enter digits only.");
            return;
        }
        if (byAccount) {
            Transaction[] found = transactions.findByAccountNo((int) no);
            Object[][] rows = new Object[found.length][];
            for (int i = 0; i < found.length; i++) rows[i] = row(found[i]);
            table.setRows(rows);
            if (found.length == 0) {
                banner.show(ResultBanner.Kind.ERROR, "Not found", "No transactions for account " + no + ".");
            } else {
                banner.show(ResultBanner.Kind.SUCCESS, found.length + (found.length == 1 ? " transaction" : " transactions")
                        + " found for account " + no, "Search type: linear search");
            }
        } else {
            TransactionService.SearchResult r = transactions.findByTransactionNo((int) no);
            if (r.transaction() == null) {
                table.setRows(new Object[0][]);
                banner.show(ResultBanner.Kind.ERROR, "Not found",
                        "No transaction with number " + no + ".",
                        "Search type: binary search \u00B7 Comparisons: " + r.comparisons());
            } else {
                table.setRows(new Object[][] { row(r.transaction()) });
                banner.show(ResultBanner.Kind.SUCCESS, "Transaction #" + no + " found",
                        "Search type: binary search \u00B7 Comparisons: " + r.comparisons());
            }
        }
    }

    // Opening the page again starts from a clean form and an empty result list
    @Override
    public void refresh() {
        field.setText("");
        table.setRows(new Object[0][]);
        banner.clear();
    }
}
