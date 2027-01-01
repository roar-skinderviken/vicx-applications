package no.vicx.ktor.user

import no.vicx.ktor.db.model.VicxUser
import no.vicx.ktor.user.vm.UserVm

fun VicxUser.toViewModel() =
    UserVm(
        username = username,
        name = name,
        email = email,
        hasImage = userImage != null,
    )
