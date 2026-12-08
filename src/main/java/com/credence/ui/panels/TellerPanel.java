package com.credence.ui.panels;

import com.credence.constants.BankConstants;
import com.credence.models.Account;
import com.credence.models.TellerRequest;
import com.credence.models.Transaction;
import com.credence.services.AccountService;
import com.credence.services.TellerService;
import com.credence.ui.Theme;
import com.credence.ui.components.QueueSlots;
import com.credence.ui.components.ResultBanner;
import com.credence.ui.components.SectionCard;
import com.credence.ui.components.StyledButton;
import com.credence.ui.components.UiKit;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Screen 6: show the waiting customers and serve the next one.
// TellerService decides the outcome; this panel only displays it.
public class TellerPanel extends JPanel implements Refreshable {
    private final TellerService teller;
    private final AccountService accounts;
    private final QueueSlots slots = new QueueSlots();
    private final JLabel countLabel = new JLabel();
    private final StyledButton serveButton = new StyledButton("Serve next customer", StyledButton.Kind.PRIMARY);
    private final ResultBanner banner = new ResultBanner("Press \u201CServe next customer\u201D to serve the first customer in the line.");

    public TellerPanel(TellerService teller, AccountService accounts) {
        this.teller = teller;
        this.accounts = accounts;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));

        SectionCard card = new SectionCard("Teller line", "Customers are served in the order they joined.");
        countLabel.setFont(Theme.sans(Font.BOLD, 12.5f));
        countLabel.setForeground(Theme.GOLD_DARK);
        card.header().add(countLabel, BorderLayout.EAST);
        card.body().add(slots, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        serveButton.setName("serveBtn");
        actions.add(serveButton);
        card.body().add(actions, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(card, BorderLayout.NORTH);
        top.add(banner, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        serveButton.addActionListener(e -> onServe());
        refresh();
    }

    private void onServe() {
        TellerService.ServeResult r = teller.serveNext();
        TellerRequest req = r.request();
        String serving = null;
        String request = null;
        if (req != null) {
            Account a = accounts.findAccount(req.getAccountNo());
            serving = "Now serving: Account " + req.getAccountNo()
                    + (a == null ? "" : " (" + a.getHolderName() + ")");
            request = "Request: " + req.getType() + " " + UiKit.money(req.getAmount());
        }
        switch (r.status()) {
            case SERVED -> {
                Transaction t = r.transaction();
                banner.show(ResultBanner.Kind.SUCCESS, "Receipt \u2014 transaction #" + t.getTransactionNo(),
                        serving, request,
                        "Transaction number: #" + t.getTransactionNo(),
                        "New balance: " + UiKit.money(r.newBalance()));
            }
            case INSUFFICIENT_BALANCE -> banner.show(ResultBanner.Kind.ERROR, "Insufficient balance",
                    serving, request,
                    "Current balance: " + UiKit.money(r.newBalance()),
                    "The request was rejected and no transaction number was used.");
            case NO_CUSTOMERS -> banner.show(ResultBanner.Kind.INFO, "No customers waiting",
                    "The teller line is empty.");
            case UNDO_HISTORY_FULL -> banner.show(ResultBanner.Kind.ERROR, "Undo history is full",
                    serving, request,
                    "Undo a transaction to free space. The customer stays at the front of the line.");
            case LOG_FULL -> banner.show(ResultBanner.Kind.ERROR, "Transaction log is full",
                    serving, request,
                    "The log holds " + BankConstants.TRANSACTION_LOG_CAPACITY
                            + " transactions. The customer stays at the front of the line.");
        }
        refresh();
    }

    @Override
    public void refresh() {
        TellerRequest[] waiting = teller.getWaitingRequests();
        countLabel.setText(waiting.length + " / " + BankConstants.TELLER_LINE_CAPACITY + " waiting");
        slots.setRequests(waiting, accounts);
    }
}
