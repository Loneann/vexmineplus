package dev.lonean.vexmineplus.client.apollo

import java.util.UUID

/**
 * Added to entity render states (1.21.4+) so Apollo effects can tell which entity a state belongs to.
 */
interface ApolloRenderStateAccess {
    fun `vexmineplus$apolloEntityId`(): Int = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$apolloUuid`(): UUID? = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$setApolloEntity`(entityId: Int, uuid: UUID): Unit = throw AssertionError("implemented by a mixin")
}
