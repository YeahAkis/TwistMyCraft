package org.notionsmp.twistmycraft.challenge;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ChallengeDefinition {
    String id();

    String name();

    ChallengeMode mode();

    ChallengeTiming timing();

    int durationSeconds() default 0;
}
