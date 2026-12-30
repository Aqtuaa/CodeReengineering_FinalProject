package com.binus.legacystore.report;

import java.util.Date;

public abstract class BaseReportTemplate {

	protected static final String DIVIDER = "====================================================\n";
	protected static final String SUB_DIVIDER = "----------------------------------------------------\n";

	public final String generate() {
		StringBuilder sb = new StringBuilder();
		sb.append(DIVIDER);
		sb.append(getTitle()).append("\n");
		sb.append(DIVIDER);
		sb.append("Generated: ").append(new Date()).append("\n\n");
		sb.append(buildBody());
		sb.append(DIVIDER);
		return sb.toString();
	}

	protected abstract String getTitle();

	protected abstract String buildBody();
}
