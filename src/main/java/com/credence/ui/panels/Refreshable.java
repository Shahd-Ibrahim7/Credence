package com.credence.ui.panels;

// أي شاشة بتعرض بيانات حية بتنفّذ ده، والـ AppShell بينادي refresh() كل ما الشاشة تتفتح
public interface Refreshable {
    void refresh();
}
