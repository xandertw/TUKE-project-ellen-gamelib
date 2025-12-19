    package sk.tuke.kpi.oop.game.actions;

    import sk.tuke.kpi.gamelib.Scene;
    import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
    import sk.tuke.kpi.oop.game.Keeper;
    import sk.tuke.kpi.oop.game.items.Backpack;
    import sk.tuke.kpi.oop.game.items.Collectible;

    public class Drop<K extends Keeper> extends AbstractAction<K> {

        public Drop() {
        }

        @Override
        public void execute(float deltaTime) {
            if (isDone()) return;

            K keeper = getActor();
            if (keeper == null) {
                setDone(true);
                return;
            }

            Backpack backpack = keeper.getBackpack();
            if (backpack == null) {
                setDone(true);
                return;
            }

            Collectible item = backpack.peek();
            if (item == null) {
                setDone(true);
                return;
            }

            backpack.remove(item);

            Scene scene = keeper.getScene();
            if (scene != null) {
                int x = keeper.getPosX();
                int y = keeper.getPosY();
                scene.addActor(item, x, y);
            }

            setDone(true);
        }
    }
