package org.firstinspires.ftc.teamcode.opmodes.autos;

import java.util.function.Function;

public abstract class ReusableState<D, A> implements AutoState<D> {
	private final String name;
	private final Function<D, A> dataProvider;
	private final AutoState<D> next;

	protected ReusableState(
			String name,
			Function<D, A> dataProvider,
			AutoState<D> next
	) {
		this.name = name;
		this.dataProvider = dataProvider;
		this.next = next;
	}

	@Override
	public String getName(){
		return name;
	}

	@Override
	public final void enter(AutoContext ctx, D data) {
		onEnter(ctx, dataProvider.apply(data));
	}

	@Override
	public final AutoState<D> update(AutoContext ctx, D data) {
		A stateData = dataProvider.apply(data);

		return onUpdate(ctx, stateData) ? next : this;
	}

	@Override
	public final void leave(AutoContext ctx, D data) {
		onLeave(ctx, dataProvider.apply(data));
	}

	protected void onEnter(AutoContext ctx, A data) {}

	/**
	 * @return true when this state has completed.
	 */
	protected abstract boolean onUpdate(AutoContext ctx, A data);

	protected void onLeave(AutoContext ctx, A data) {}
}