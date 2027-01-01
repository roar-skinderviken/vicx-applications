"use client"

import React, {useEffect, useState} from "react"
import {Card, Dropdown, DropdownItem, Spinner} from "flowbite-react"
import Image from "next/image"
import UpdateNameForm from "@/app/user/dashboard/components/UpdateNameForm"
import UpdateEmailAddressForm from "@/app/user/dashboard/components/UpdateEmailAddressForm"
import UpdateProfileImageForm from "@/app/user/dashboard/components/UpdateProfileImageForm"
import {extractUserOrSignOut} from "@/auth/tokenUtils"
import {getSession} from "next-auth/react"
import {FaPencilAlt} from "react-icons/fa"
import {HelperText} from "flowbite-react"
import {parseProblemDetails} from "@/utils/problemDetails"

/** Displays profile details and editing controls for Vicx-managed users. */
const ProfileCard = ({nonVicxUserInfo}: {
    nonVicxUserInfo?: {
        username: string
        name: string
        email: string
        image?: string
    }
}) => {
    const [editingField, setEditingField] = useState<string | null>(null)
    const [isLoading, setIsLoading] = useState(false)
    const [userInfo, setUserInfo] = useState(nonVicxUserInfo)
    const [updateResult, setUpdateResult] = useState("")
    const [apiError, setApiError] = useState<string>()

    const isVicxUser = !nonVicxUserInfo

    const handleOnCancel = () => setEditingField(null)

    /** Clears errors, closes the editor, and refreshes the profile after an update. */
    const handleOnUpdateSuccess = async (message: string) => {
        setUpdateResult(message)
        setApiError(undefined)
        setEditingField(null)
        await loadUserFromBackend()
    }

    /** Toggles the editor for a profile field and clears stale feedback. */
    const handleEditToggle = (field: string) => {
        setUpdateResult("")
        setApiError(undefined)
        setEditingField(editingField === field ? null : field)
    }

    /** Deletes the current profile image and displays any API error. */
    const deleteCurrentProfileImage = () => {
        setIsLoading(true)
        setApiError(undefined)
        getSession()
            .then(extractUserOrSignOut)
            .then(() => fetch("/api/user/image", {method: "DELETE"}))
            .then(async (response) => {
                if (!response.ok) throw await response.json()
            })
            .then(() => {
                setUpdateResult("Image successfully deleted")
                return loadUserFromBackend()
            })
            .catch((error) => setApiError(parseProblemDetails(error).detail))
            .finally(() => setIsLoading(false))
    }

    /** Loads the current user's profile and displays any API error. */
    const loadUserFromBackend = async () => {
        setIsLoading(true)
        setApiError(undefined)

        try {
            const response = await fetch("/api/user")
            if (!response.ok) {
                setApiError(parseProblemDetails(await response.json()).detail)
                return
            }

            const data = await response.json()
            setUserInfo({
                username: data.username,
                name: data.name,
                email: data.email,
                image: data.hasImage ? `/api/user/image?timestamp=${Date.now()}` : undefined
            })
        } catch (error) {
            setApiError(parseProblemDetails(error).detail)
        } finally {
            setIsLoading(false)
        }
    }

    useEffect(() => {
        if (isVicxUser) void loadUserFromBackend()
    }, [isVicxUser])

    if (isLoading) return <Card className="max-w-md sm:max-w-lg md:max-w-xl lg:max-w-2xl m-2 w-full">
        <div className="flex flex-col items-center">
            <Spinner aria-label="Loading user info" size="xl"/>
        </div>
    </Card>

    if (!userInfo) {
        if (!apiError) return <></>

        return (
            <Card className="max-w-md sm:max-w-lg md:max-w-xl lg:max-w-2xl m-2 w-full">
                <div role="alert">
                    <HelperText color="failure">{apiError}</HelperText>
                </div>
            </Card>
        )
    }

    return (
        <Card className="max-w-md sm:max-w-lg md:max-w-xl lg:max-w-2xl m-2 w-full">
            {apiError && (
                <div role="alert">
                    <HelperText color="failure">{apiError}</HelperText>
                </div>
            )}
            <div className="flex flex-col items-center">
                {editingField === "image"
                    ? <UpdateProfileImageForm
                        onUploadSuccess={handleOnUpdateSuccess}
                        onCancel={handleOnCancel}
                    />
                    : <div className="relative flex items-center justify-center mb-4">
                        {userInfo.image
                            ? <Image
                                alt={`${userInfo.username} image`}
                                className="w-32 h-32 rounded-full"
                                width={64}
                                height={64}
                                src={userInfo.image}
                            />
                            : <div
                                className="w-32 h-32 rounded-full bg-gray-200 flex items-center justify-center text-gray-500">
                                No Image
                            </div>}

                        {isVicxUser && <div className="absolute top-0 right-0">
                            <Dropdown
                                arrowIcon={false}
                                size="xs"
                                placement="right-start"
                                aria-label="Profile image options"
                                label={<FaPencilAlt aria-hidden="true" size={16}/>}
                                theme={{floating: {target: "w-8 h-8 rounded-full"}}}
                            >
                                <DropdownItem
                                    onClick={() => handleEditToggle("image")}
                                    className="text-nowrap">Upload new image</DropdownItem>

                                {userInfo.image && (
                                    <DropdownItem
                                        onClick={deleteCurrentProfileImage}
                                        className="text-nowrap">Delete image</DropdownItem>)}
                            </Dropdown>
                        </div>}
                    </div>}

                <h5 className="mb-1 text-xl font-medium text-gray-900 dark:text-white">
                    {userInfo.username}
                </h5>

                {/* Name Field */}
                {editingField === "name"
                    ? <UpdateNameForm
                        currentName={userInfo.name}
                        onUpdateSuccess={handleOnUpdateSuccess}
                        onCancel={handleOnCancel}
                    />
                    : <div className="flex items-center justify-center gap-2 w-full">
                        <span className="text-gray-500 dark:text-gray-400">{userInfo.name}</span>
                        {isVicxUser && <FaPencilAlt
                            className="cursor-pointer"
                            onClick={() => handleEditToggle("name")}
                            title="Edit name"
                            size={16}
                        />}
                    </div>}

                {/* Email Field */}
                {editingField === "email"
                    ? <UpdateEmailAddressForm
                        currentEmailAddress={userInfo.email}
                        onUpdateSuccess={handleOnUpdateSuccess}
                        onCancel={handleOnCancel}
                    />
                    : <div className="flex items-center justify-center gap-2 w-full mt-2">
                        <span className="text-gray-500 dark:text-gray-400">{userInfo.email}</span>
                        {isVicxUser && <FaPencilAlt
                            className="cursor-pointer"
                            onClick={() => handleEditToggle("email")}
                            title="Edit email"
                            size={16}
                        />}
                    </div>}
            </div>

            {updateResult &&
                <h2 className="text-xl font-semibold text-gray-800 text-center flex items-center justify-center gap-2">
                    <span className="text-green-500">✓</span>
                    {updateResult}
                </h2>}

        </Card>
    )
}

export default ProfileCard
