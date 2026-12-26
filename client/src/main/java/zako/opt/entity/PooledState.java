package zako.opt.entity;

public interface PooledState {
    Object zakoopt$state();

    Object zakoopt$stateOwner();

    void zakoopt$setState(Object obj, Object obj2);
}
