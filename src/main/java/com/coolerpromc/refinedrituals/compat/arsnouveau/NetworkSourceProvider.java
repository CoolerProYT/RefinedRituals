package com.coolerpromc.refinedrituals.compat.arsnouveau;

import com.coolerpromc.refinedrituals.ritual.NetworkAccess;
import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import com.hollingsworth.arsnouveau.api.source.ISpecialSourceProvider;
import net.minecraft.core.BlockPos;

public class NetworkSourceProvider implements ISpecialSourceProvider {
    private final BlockPos pos;
    private final ISourceTile source;

    public NetworkSourceProvider(BlockPos pos, NetworkAccess network) {
        this.pos = pos;
        this.source = new NetworkSourceTile(network);
    }

    @Override
    public ISourceTile getSource() {
        return this.source;
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public BlockPos getCurrentPos() {
        return this.pos;
    }

    private record NetworkSourceTile(NetworkAccess network) implements ISourceTile {
        @Override
        public int getTransferRate() {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean canAcceptSource() {
            return false;
        }

        @Override
        public int getSource() {
            return (int) this.network.extractSource(Integer.MAX_VALUE, true);
        }

        @Override
        public int getMaxSource() {
            return Integer.MAX_VALUE;
        }

        @Override
        public int setSource(int source) {
            return getSource();
        }

        @Override
        public int addSource(int source) {
            this.network.insertSource(source);
            return getSource();
        }

        @Override
        public int removeSource(int source) {
            return getSource() - (int) this.network.extractSource(source, false);
        }

        @Override
        public int removeSource(int source, boolean simulate) {
            return (int) this.network.extractSource(source, simulate);
        }
    }
}
