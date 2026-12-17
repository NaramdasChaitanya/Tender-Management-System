package com.hit.util;

/** Status vocabularies shared by models, DAOs and views. */
public final class Statuses {
    private Statuses() { }

    public static final class Role {
        public static final String SUPPLIER = "SUPPLIER";
        public static final String EVALUATOR = "EVALUATOR";
        public static final String ADMIN = "ADMIN";
        public static final String SCHEDULER = "SCHEDULER";
    }

    public static final class User {
        public static final String ACTIVE = "ACTIVE";
        public static final String SUSPENDED = "SUSPENDED";
    }

    public static final class Tender {
        public static final String DRAFT = "DRAFT";
        public static final String PUBLISHED = "PUBLISHED";
        public static final String CLOSED = "CLOSED";
        public static final String UNDER_EVALUATION = "UNDER_EVALUATION";
        public static final String AWARDED = "AWARDED";
        public static final String CANCELLED = "CANCELLED";
    }

    public static final class Bid {
        public static final String SUBMITTED = "SUBMITTED";
        public static final String WITHDRAWN = "WITHDRAWN";
        public static final String DISQUALIFIED = "DISQUALIFIED";
        public static final String ACCEPTED = "ACCEPTED";
        public static final String REJECTED = "REJECTED";
    }

    public static final class Empanelment {
        public static final String PENDING = "PENDING";
        public static final String APPROVED = "APPROVED";
        public static final String REJECTED = "REJECTED";
        public static final String SUSPENDED = "SUSPENDED";
    }

    public static final class Job {
        public static final String PENDING = "PENDING";
        public static final String EXECUTED = "EXECUTED";
        public static final String CANCELLED = "CANCELLED";
        public static final String CLOSE_TENDER = "CLOSE_TENDER";
    }

    public static final class Award {
        public static final String ISSUED = "ISSUED";
    }
}