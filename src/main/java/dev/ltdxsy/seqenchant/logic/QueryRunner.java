package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.ResolvedTemplate;
import dev.ltdxsy.seqenchant.core.SequenceSlot;
import dev.ltdxsy.seqenchant.core.TriggerBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * 按槽内模板顺序逐个询问；每个模板各自扣费、各自结算。
 * 触发条件是否成立由调用方以 Predicate 传入（触发条件组块清单待定）。
 */
public final class QueryRunner {
    private QueryRunner() {
    }

    public static List<TemplateOutcome> run(SequenceSlot slot, double availableCost, Predicate<TriggerBlock> triggerFires) {
        Objects.requireNonNull(slot, "slot");
        Objects.requireNonNull(triggerFires, "triggerFires");
        if (!(availableCost >= 0) || Double.isInfinite(availableCost)) {
            throw new IllegalArgumentException("availableCost must be finite and >= 0");
        }

        double pool = availableCost;
        List<TemplateOutcome> outcomes = new ArrayList<>();
        for (int i = 0; i < slot.size(); i++) {
            ResolvedTemplate r = slot.templates().get(i).resolve();
            if (r.skipped() || !triggerFires.test(r.trigger().orElseThrow())) {
                outcomes.add(TemplateOutcome.skipped(i));
                continue;
            }
            if (!r.hasEffect() || !r.hasTarget()) {
                outcomes.add(TemplateOutcome.noop(i));
                continue;
            }
            SettlementResult s = Settlement.settle(pool, r.effectAmount(), r.quality());
            pool -= s.consumed();
            outcomes.add(new TemplateOutcome(i, TemplateOutcome.Kind.SETTLED, s.consumed(), s.overload(), s.executed()));
        }
        return outcomes;
    }
}
