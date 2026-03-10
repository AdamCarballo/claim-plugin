package hudson.plugins.claim;

import hudson.Extension;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.model.Result;
import hudson.model.listeners.RunListener;

import java.io.IOException;

@Extension
public class ClaimAutoPublisher extends RunListener<Run<?, ?>> {

    @Override
    public void onCompleted(Run<?, ?> run, TaskListener listener) {
        ClaimConfig config = ClaimConfig.get();

        if (config.isGlobalAutoClaim() &&
                run.getResult() != null &&
                (run.getResult() == Result.FAILURE || run.getResult() == Result.UNSTABLE)) {

            if (run.getAction(ClaimBuildAction.class) == null) {
                //run.addAction(new ClaimBuildAction());

                ClaimBuildAction action = new ClaimBuildAction();
                run.addAction(action);

                // check if previous build was claimed
                Run<?, ?> prev = run.getPreviousBuild();
                if (prev != null) {
                    ClaimBuildAction prevAction = prev.getAction(ClaimBuildAction.class);
                    if (prevAction != null && prevAction.isClaimed() && prevAction.isSticky()) {
                        prevAction.copyTo(action);
                    }
                }

                try {
                    run.save();
                } catch (IOException e) {
                    //throw new RuntimeException(e); Ignore?
                }

                listener.getLogger().println("[ClaimPlugin] Automatically attached claim action to failed build.");
            }
        }
    }
}
