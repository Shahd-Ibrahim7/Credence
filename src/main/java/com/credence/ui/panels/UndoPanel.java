package com.credence.ui.panels;

import com.credence.constants.BankConstants;
import com.credence.models.Transaction;
import com.credence.services.TransactionService;
import com.credence.ui.Theme;
import com.credence.ui.components.DataTable;
import com.credence.ui.components.ResultBanner;
import com.credence.ui.components.SectionCard;
import com.credence.ui.components.StyledButton;
import com.credence.ui.components.UiKit;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Screen 7: the undo history (newest first) and the Undo last transaction action.
public class UndoPanel extends JPanel implements Refreshable {
    private final TransactionService transactions;
    private final DataTable table = new DataTable("Nothing to undo. The undo history is empty.",
            "Position", "Transaction", "Account", "Type", "Amount").alignRight(4);
    private final JLabel countLabel = new JLabel();
    private final StyledButton undoButton = new StyledButton("Undo last transaction", StyledButton.Kind.DANGER);
    private final ResultBanner banner = new ResultBanner("Undo reverses the most recent transaction in the bank.");

    public UndoPanel(TransactionService transactions) {
        this.transactions = transactions;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));

        SectionCard card = new SectionCard("Undo history",
                "The most recent transaction is on top and is the next one to be undone.");
        countLabel.setFont(Theme.sans(Font.BOLD, 12.5f));
        countLabel.setForeground(Theme.GOLD_DARK);
        card.header().add(countLabel, BorderLayout.EAST);
        card.body().add(table, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        undoButton.setName("undoBtn");
        actions.add(undoButton);
        card.body().add(actions, BorderLayout.SOUTH);

        add(banner, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);

        undoButton.addActionListener(e -> onUndo());
        refresh();
    }

    private void onUndo() {
        TransactionService.UndoResult r = transactions.undoLast();
        if (r == null) {
            banner.show(ResultBanner.Kind.INFO, "Nothing to undo",
                    "There is no transaction in the undo history.");
        } else {
            Transaction t = r.transaction();
            banner.show(ResultBanner.Kind.SUCCESS, "Transaction #" + t.getTransactionNo() + " was undone",
                    t.getType() + " " + UiKit.money(t.getAmount()) + " on account " + t.getAccountNo(),
                    "New balance: " + UiKit.money(r.newBalance()),
                    "The transaction stays in the log with status Reversed.");
        }
        refresh();
    }

    @Override
    public void refresh() {
        Transaction[] history = transactions.getUndoHistory();
        Object[][] rows = new Object[history.length][];
        for (int i = 0; i < history.length; i++) {
            Transaction t = history[i];
            rows[i] = new Object[] { i == 0 ? "Top" : String.valueOf(i + 1), "#" + t.getTransactionNo(),
                    t.getAccountNo(), t.getType().toString(), UiKit.money(t.getAmount()) };
        }
        table.setRows(rows);
        countLabel.setText(history.length + " / " + BankConstants.UNDO_STACK_CAPACITY + " in history");
    }
}
