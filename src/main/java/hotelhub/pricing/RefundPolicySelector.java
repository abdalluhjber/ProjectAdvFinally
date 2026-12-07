package hotelhub.pricing;
import hotelhub.model.Membership;
import java.util.Map;
import java.util.Objects;
public final class RefundPolicySelector {
    private final RefundPolicy defaultPolicy;
    private final Map<Membership, RefundPolicy> specialPolicies;
    public RefundPolicySelector(RefundPolicy defaultPolicy, Map<Membership, RefundPolicy> specialPolicies) {
        this.defaultPolicy = Objects.requireNonNull(defaultPolicy);
        this.specialPolicies = Map.copyOf(specialPolicies);
    }
    public RefundPolicy forMembership(Membership membership) {
        return specialPolicies.getOrDefault(membership, defaultPolicy);
    }
}