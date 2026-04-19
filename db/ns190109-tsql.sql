USE [PackageTransportSystem]
go

CREATE TRIGGER [TR_TransportOffer_AcceptAnOffer]
ON [TransportOffer]
AFTER DELETE
AS
BEGIN
	DECLARE @IdPack INT

	SELECT @IdPack = [IdPack]
	FROM [deleted]

	DELETE FROM [TransportOffer]
	WHERE [IdPack] = @IdPack
END
go

CREATE PROCEDURE [SP_GrantCourierRequest]
    @Username VARCHAR(100),
    @Granted BIT OUTPUT
AS
BEGIN
	BEGIN TRY
		DECLARE @IdUser	INT
		DECLARE @IdVeh INT

		SELECT @IdUser = [IdUser]
		FROM [User]
		WHERE [Username] = @Username

		IF @IdUser IS NULL
		BEGIN
			SET @Granted = 0
			RETURN
		END

		SELECT @IdVeh = [IdVeh]
		FROM [CourierRequest]
		WHERE [IdUser] = @IdUser

		IF @IdVeh IS NULL
		BEGIN
			SET @Granted = 0
			RETURN
		END

		BEGIN TRANSACTION
			INSERT
			INTO [Courier]
			([IdCour], [IdVeh])
			VALUES
			(@IdUser, @IdVeh)

			DELETE
			FROM [CourierRequest]
			WHERE [IdUser] = @IdUser

			SET @Granted = 1
		COMMIT TRANSACTION
	END TRY
	BEGIN CATCH
		SET @Granted = 0
		ROLLBACK TRANSACTION
	END CATCH
END
go
