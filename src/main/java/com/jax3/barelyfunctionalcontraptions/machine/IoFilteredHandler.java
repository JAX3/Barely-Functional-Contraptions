package com.jax3.barelyfunctionalcontraptions.machine;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * What one face of a machine offers pipes, narrowed by its I/O panel: the same slots as {@code handler}, but nothing goes
 * in unless the face's mode lets items in, and nothing comes out unless it lets them out. For a machine whose pipes see
 * one shared view of its slots (the Mycelial Generator), rather than {@link InventoryHolder}'s face methods.
 */
public final class IoFilteredHandler<T extends Resource> implements ResourceHandler<T> {
    private final ResourceHandler<T> handler;
    private final IoMode mode;

    private IoFilteredHandler(ResourceHandler<T> handler, IoMode mode) {
        this.handler = handler;
        this.mode = mode;
    }

    /** {@code handler} as seen through a face set to {@code mode}: itself for Input/Output, nothing for Off. */
    public static <T extends Resource> @Nullable ResourceHandler<T> of(@Nullable ResourceHandler<T> handler, IoMode mode) {
        if (handler == null || mode == IoMode.OFF) return null;
        return mode == IoMode.BOTH ? handler : new IoFilteredHandler<>(handler, mode);
    }

    @Override
    public int size() {
        return handler.size();
    }

    @Override
    public T getResource(int index) {
        return handler.getResource(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        return handler.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        return handler.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, T resource) {
        return mode.canInsert() && handler.isValid(index, resource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        return mode.canInsert() ? handler.insert(index, resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        return mode.canExtract() ? handler.extract(index, resource, amount, transaction) : 0;
    }
}
