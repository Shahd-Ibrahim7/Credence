package com.credence.ui.panels;

import com.credence.models.Account;
import com.credence.services.AccountService;
import com.credence.ui.components.ResultBanner;
import com.credence.ui.components.SectionCard;
import com.credence.ui.components.StyledButton;
import com.credence.ui.components.StyledTextField;
import com.credence.ui.components.UiKit;
import com.credence.utils.Validator;
import java.awt.BorderLayout;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Screen 11: enter an account number, see the holder name and balance.
public class CheckBalancePanel extends JPanel implements Refreshable {
    private final AccountService accounts;
    private final StyledTextField field = new StyledTextField("Account number");
    private final StyledButton button = new StyledButton("Check balance", StyledButton.Kind.PRIMARY);
    private final ResultBanner banner = new ResultBanner("The holder name and balance will appear here.");

    public CheckBalancePanel(AccountService accounts) {
        this.accounts = accounts;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));
        field.setName("balanceAccount");
        button.setName("balanceBtn");

        SectionCard card = new SectionCard("Check balance", "Enter your account number.");
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        JLabel l = UiKit.fieldLabel("Account number");
        l.setAlignmentX(0f);
        field.setAlignmentX(0f);
        button.setAlignmentX(0f);
        col.add(l);
        col.add(javax.swing.Box.createVerticalStrut(6));
        col.add(field);
        col.add(javax.swing.Box.createVerticalStrut(14));
        JPanel b = new JPanel(new BorderLayout());
        b.setOpaque(false);
        b.setAlignmentX(0f);
        b.add(button, BorderLayout.WEST);
        col.add(b);
        card.body().add(col, BorderLayout.NORTH);

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(card, BorderLayout.NORTH);
        top.add(banner, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        button.addActionListener(e -> onCheck());
        field.addActionListener(e -> onCheck());
    }

    private void onCheck() {
        long no = Validator.parseWholeNumber(field.getText().trim());
        if (no < 0 || no > 999_999_999L) {
            banner.show(ResultBanner.Kind.ERROR, "Invalid account number", "Enter digits only, for example 5001.");
            return;
        }
        Account a = accounts.findAccount((int) no);
        if (a == null) {
            banner.show(ResultBanner.Kind.ERROR, "Account not found", "There is no account with number " + no + ".");
        } else {
            banner.show(ResultBanner.Kind.SUCCESS, "Account " + a.getAccountNo(),
                    "Holder name: " + a.getHolderName(),
                    "Balance: " + UiKit.money(a.getBalance()));
        }
    }

    // Opening the page again starts from a clean form (no old balance left on screen)
    @Override
    public void refresh() {
        field.setText("");
        banner.clear();
    }
}
