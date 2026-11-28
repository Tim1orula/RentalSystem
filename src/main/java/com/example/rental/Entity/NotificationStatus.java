package com.example.rental.entity;

/**
 * PENDING: queued, waiting for its next attempt time.
 * SENDING: claimed by a dispatcher; reverts to due after claimedUntil.
 * SENT: accepted by the provider.
 * DELIVERED: reserved for provider delivery receipts (not wired yet).
 * FAILED: permanently failed or attempts exhausted.
 */
public enum NotificationStatus { PENDING, SENDING, SENT, DELIVERED, FAILED }
