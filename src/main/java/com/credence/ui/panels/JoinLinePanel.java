package com.credence.ui.panels;

import com.credence.constants.BankConstants;
import com.credence.models.Account;
import com.credence.models.TransactionType;
import com.credence.services.AccountService;
import com.credence.services.TellerService;
import com.credence.ui.Theme;
import com.credence.ui.components.QueueSlots;
import com.credence.ui.components.ResultBanner;
import com.credence.ui.components.SectionCard;
import com.credence.ui.components.SegmentedControl;
import com.credence.ui.components.StyledButton;
import com.credence.ui.components.StyledTextField;
import com.credence.ui.components.UiKit;
import com.credence.utils.Validator;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Screen 10: join the teller line for a deposit or a withdrawal.
public class JoinLinePanel extends JPanel implements Refreshable {
    private final TellerService teller;
    private final AccountService accounts;
    private final StyledTextField accountField = new StyledTextField("Account number");
    private final StyledTextField amountField = new StyledTextField("Amount (whole number)");
    private final SegmentedControl typeControl = new SegmentedControl("Deposit", "Withdraw");
    private final StyledButton joinButton = new StyledButton("Join the line", StyledButton.Kind.PRIMARY);
    private final ResultBanner banner = new ResultBanner("Your position in the line will appear here.");
    private final QueueSlots slots = new QueueSlots();
    private final JLabel countLabel = new JLabel();

    public JoinLinePanel(TellerService teller, AccountService accounts) {
        this.teller = teller;
        this.accounts = accounts;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));
        accountField.setName("joinAccount");
        amountField.setName("joinAmount");
        typeControl.setName("joinType");
        joinButton.setName("joinBtn");

        SectionCard form = new SectionCard("Join the teller line",
                "Choose a deposit or a withdrawal. You are served in order.");
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        addRow(col, UiKit.fieldLabel("Account number"), accountField);
        addRow(col, UiKit.fieldLabel("Request"), typeControl);
        addRow(col, UiKit.fieldLabel("Amount"), amountField);
        joinButton.setAlignmentX(0f);
        col.add(javax.swing.Box.createVerticalStrut(4));
        col.add(joinButton);
        form.body().add(col, BorderLayout.NORTH);

        SectionCard line = new SectionCard("The line right now", "Capacity is " + BankConstants.TELLER_LINE_CAPACITY + " customers.");
        countLabel.setFont(Theme.sans(Font.BOLD, 12.5f));
        countLabel.setForeground(Theme.GOLD_DARK);
        line.header().add(countLabel, BorderLayout.EAST);
        line.body().add(slots, BorderLayout.NORTH);

        JPanel row = new JPanel(new GridLayout(1, 2, 20, 0));
        row.setOpaque(false);
        row.add(form);
        row.add(line);
        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(row, BorderLayout.NORTH);
        top.add(banner, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        joinButton.addActionListener(e -> onJoin());
        amountField.addActionListener(e -> onJoin());
        accountField.addActionListener(e -> amountField.requestFocusInWindow());
        refresh();
    }

    private void addRow(JPanel col, JLabel label, JComponent field) {
        label.setAlignmentX(0f);
        field.setAlignmentX(0f);
        col.add(label);
        col.add(javax.swing.Box.createVerticalStrut(6));
        col.add(field);
        col.add(javax.swing.Box.createVerticalStrut(14));
    }

    private void onJoin() {
        long no = Validator.parseWholeNumber(accountField.getText().trim());
        if (no < 0 || no > 999_999_999L) {
            banner.show(ResultBanner.Kind.ERROR, "Invalid account number", "Enter digits only, for example 5001.");
            accountField.requestFocusInWindow();
            return;
        }
        long amount = Validator.parseWholeNumber(amountField.getText().trim());
        if (!Validator.isValidAmount(amount)) {
            banner.show(ResultBanner.Kind.ERROR, "Invalid amount",
                    "Enter a positive whole number (max " + UiKit.money(BankConstants.MAX_AMOUNT) + ").");
            amountField.requestFocusInWindow();
            return;
        }
        TransactionType type = typeControl.getSelectedIndex() == 0 ? TransactionType.DEPOSIT : TransactionType.WITHDRAW;
        TellerService.JoinResult r = teller.joinLine((int) no, type, amount);
        switch (r.status()) {
            case QUEUED -> {
                Account a = accounts.findAccount((int) no);
                banner.show(ResultBanner.Kind.SUCCESS, "Request accepted",
                        "Your position in the line: " + r.position(),
                        "Account " + no + " (" + a.getHolderName() + ") \u00B7 " + type + " " + UiKit.money(amount));
                amountField.setText("");
            }
            case LINE_FULL -> banner.show(ResultBanner.Kind.ERROR, "Line is full",
                    "Please come back later.");
            case ACCOUNT_NOT_FOUND -> banner.show(ResultBanner.Kind.ERROR, "Account not found",
                    "There is no account with number " + no + ".");
            case INVALID_AMOUNT -> banner.show(ResultBanner.Kind.ERROR, "Invalid amount",
                    "Enter a positive whole number.");
        }
        refresh();
    }

    @Override
    public void refresh() {
        var waiting = teller.getWaitingRequests();
        countLabel.setText(waiting.length + " / " + BankConstants.TELLER_LINE_CAPACITY + " waiting");
        slots.setRequests(waiting, null);   // customers do not see other people's names
    }
}
